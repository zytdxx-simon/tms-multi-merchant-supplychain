/*
*  Copyright 2019-2020 Zheng Jie
*
*  Licensed under the Apache License, Version 2.0 (the "License");
*  you may not use this file except in compliance with the License.
*  You may obtain a copy of the License at
*
*  http://www.apache.org/licenses/LICENSE-2.0
*
*  Unless required by applicable law or agreed to in writing, software
*  distributed under the License is distributed on an "AS IS" BASIS,
*  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
*  See the License for the specific language governing permissions and
*  limitations under the License.
*/
package me.zhengjie.modules.goods.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import me.zhengjie.db.dao.ActivityDao;
import me.zhengjie.db.dao.ActivityGoodsInfoDao;
import me.zhengjie.db.dto.ActivityGoodsInfoQueryDto;
import me.zhengjie.db.dto.DetailWithGoodsInfoDto;
import me.zhengjie.db.entity.ActivityEntity;
import me.zhengjie.db.entity.ActivityGoodsInfoEntity;
import me.zhengjie.exception.EntityExistException;
import me.zhengjie.modules.goods.domain.ActivityGoodsInfo;
import me.zhengjie.modules.goods.repository.ActivityGoodsInfoRepository;
import me.zhengjie.modules.goods.service.ActivityGoodsInfoService;
import me.zhengjie.modules.goods.service.dto.ActivityGoodsInfoCreateDto;
import me.zhengjie.modules.goods.service.dto.ActivityGoodsInfoDto;
import me.zhengjie.modules.goods.service.dto.ActivityGoodsInfoQueryCriteria;
import me.zhengjie.modules.goods.service.dto.ActivityGoodsInfoUpdateDto;
import me.zhengjie.modules.goods.service.mapstruct.ActivityGoodsInfoMapper;
import me.zhengjie.utils.*;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

/**
* @website https://el-admin.vip
* @description 服务实现
* @author surjur
* @date 2021-12-09
**/
@Service
@RequiredArgsConstructor
public class ActivityGoodsInfoServiceImpl implements ActivityGoodsInfoService {

    private final ActivityGoodsInfoRepository activityGoodsInfoRepository;
    private final ActivityGoodsInfoMapper activityGoodsInfoMapper;

    @Resource
    private ActivityDao activityDao;

    @Resource
    private ActivityGoodsInfoDao activityGoodsInfoDao;

    @Resource
    private me.zhengjie.db.mapper.ActivityGoodsInfoMapper activityGoodsInfoMapperCommon;

    @Override
    public Map<String,Object> queryAll(ActivityGoodsInfoQueryCriteria criteria, Pageable pageable){
        criteria.setCreateTimeStart(criteria.getCreateTimeStart());
        criteria.setCreateTimeEnd(criteria.getCreateTimeEnd());
        Page page = activityGoodsInfoMapperCommon.activityGoodsList(
                new Page<>(Convert.toLong(pageable.getPageNumber() + 1), Convert.toLong(pageable.getPageSize())),
                BeanUtil.toBean(criteria, ActivityGoodsInfoQueryDto.class)
        );

        return PageUtil.toPage(page.getRecords(), activityGoodsInfoMapperCommon.countActivityGoods(BeanUtil.toBean(criteria, ActivityGoodsInfoQueryDto.class)));
    }

    @Override
    public List<ActivityGoodsInfoDto> queryAll(ActivityGoodsInfoQueryCriteria criteria){
        return activityGoodsInfoMapper.toDto(activityGoodsInfoRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder)));
    }

    @Override
    @Transactional
    public ActivityGoodsInfoDto findById(Integer activityGoodsInfoId) {
        ActivityGoodsInfo activityGoodsInfo = activityGoodsInfoRepository.findById(activityGoodsInfoId).orElseGet(ActivityGoodsInfo::new);
        ValidationUtil.isNull(activityGoodsInfo.getActivityGoodsInfoId(),"ActivityGoodsInfo","activityGoodsInfoId",activityGoodsInfoId);
        return activityGoodsInfoMapper.toDto(activityGoodsInfo);
    }

    @Override
    public DetailWithGoodsInfoDto detailWithGoodsInfo(String goodsInfoCode) {
        return activityGoodsInfoMapperCommon.detailWithGoodsInfoDto(goodsInfoCode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivityGoodsInfoDto create(ActivityGoodsInfoCreateDto resources) {
        //查询秒杀活动ID
        ActivityEntity activityEntity = activityDao.lambdaQuery().eq(ActivityEntity::getSign, "seckill").one();

        ActivityGoodsInfo activityGoodsInfo = new ActivityGoodsInfo();
        activityGoodsInfo.copy(BeanUtil.toBean(resources, ActivityGoodsInfo.class));
        activityGoodsInfo.setActivityGoodsInfoCode(StringUtils.generateDataUniqueCode());
        activityGoodsInfo.setActivityId(activityEntity.getActivityId());
        activityGoodsInfo.setIsDelete(0);
        activityGoodsInfo.setStatus(1);
        activityGoodsInfo.setCreateTime(new Date());
        activityGoodsInfo.setActualSales(0);
        activityGoodsInfoRepository.save(activityGoodsInfo);

        return activityGoodsInfoMapper.toDto(activityGoodsInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ActivityGoodsInfoUpdateDto resources) {
        ActivityGoodsInfo activityGoodsInfo = activityGoodsInfoRepository.findById(resources.getActivityGoodsInfoId()).orElseGet(ActivityGoodsInfo::new);
        ValidationUtil.isNull( activityGoodsInfo.getActivityGoodsInfoId(),"ActivityGoodsInfo","id",resources.getActivityGoodsInfoId());
        ActivityGoodsInfo activityGoodsInfo1 = null;
        activityGoodsInfo1 = activityGoodsInfoRepository.findByActivityGoodsInfoCode(resources.getActivityGoodsInfoCode());
        if(activityGoodsInfo1 != null && !activityGoodsInfo1.getActivityGoodsInfoId().equals(activityGoodsInfo.getActivityGoodsInfoId())){
            throw new EntityExistException(ActivityGoodsInfo.class,"activity_goods_info_code",resources.getActivityGoodsInfoCode());
        }

        activityGoodsInfo.copy(BeanUtil.toBean(resources, ActivityGoodsInfo.class));
        activityGoodsInfoRepository.save(activityGoodsInfo);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer activityGoodsInfoId : ids) {
            activityGoodsInfoDao.lambdaUpdate()
                    .eq(ActivityGoodsInfoEntity::getActivityGoodsInfoId, activityGoodsInfoId)
                    .set(ActivityGoodsInfoEntity::getIsDelete, 1)
                    .update();
        }
    }

    @Override
    public void download(List<ActivityGoodsInfoDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (ActivityGoodsInfoDto activityGoodsInfo : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("活动商品编码", activityGoodsInfo.getActivityGoodsInfoCode());
            map.put("活动id", activityGoodsInfo.getActivityId());
            map.put("商品编码", activityGoodsInfo.getGoodsInfoCode());
            map.put("城市编码", activityGoodsInfo.getCityCode());
            map.put("活动销售单价", activityGoodsInfo.getSalePrice());
            map.put("售价标签", activityGoodsInfo.getPriceLabel());
            map.put("活动状态", activityGoodsInfo.getStatus());
            map.put("商品库存", activityGoodsInfo.getStock());
            map.put("销量，可进行更改", activityGoodsInfo.getSales());
            map.put("实际销量", activityGoodsInfo.getActualSales());
            map.put("开始时间", activityGoodsInfo.getStartTime());
            map.put("结束时间", activityGoodsInfo.getEndTime());
            map.put("权重", activityGoodsInfo.getWeight());
            map.put("是否已删除", activityGoodsInfo.getIsDelete());
            map.put("创建时间", activityGoodsInfo.getCreateTime());
            map.put("更新时间", activityGoodsInfo.getUpdateTime());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }
}