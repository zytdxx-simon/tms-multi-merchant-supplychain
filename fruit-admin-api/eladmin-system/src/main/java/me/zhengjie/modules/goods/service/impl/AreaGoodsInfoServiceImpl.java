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

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import me.zhengjie.db.dto.DetailWithGoodsInfoDto;
import me.zhengjie.exception.BadRequestException;
import me.zhengjie.exception.EntityExistException;
import me.zhengjie.modules.goods.domain.AreaGoodsInfo;
import me.zhengjie.modules.goods.repository.AreaGoodsInfoRepository;
import me.zhengjie.modules.goods.service.AreaGoodsInfoService;
import me.zhengjie.modules.goods.service.dto.AreaGoodsInfoDto;
import me.zhengjie.modules.goods.service.dto.AreaGoodsInfoQueryCriteria;
import me.zhengjie.modules.goods.service.mapstruct.AreaGoodsInfoMapper;
import me.zhengjie.utils.*;
import org.springframework.data.domain.Page;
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
public class AreaGoodsInfoServiceImpl implements AreaGoodsInfoService {

    private final AreaGoodsInfoRepository areaGoodsInfoRepository;
    private final AreaGoodsInfoMapper areaGoodsInfoMapper;

    @Resource
    private me.zhengjie.db.mapper.AreaGoodsInfoMapper areaGoodsInfoMapperCommon;

    @Override
    public Map<String,Object> queryAll(AreaGoodsInfoQueryCriteria criteria, Pageable pageable){
        criteria.setIsDelete(0);
        Page<AreaGoodsInfo> page = areaGoodsInfoRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder),pageable);
        return PageUtil.toPage(page.map(areaGoodsInfoMapper::toDto));
    }

    @Override
    public DetailWithGoodsInfoDto detailWithGoodsInfo(String goodsInfoCode) {
        return areaGoodsInfoMapperCommon.detailWithGoodsInfoDto(goodsInfoCode);
    }

    @Override
    public List<AreaGoodsInfoDto> queryAll(AreaGoodsInfoQueryCriteria criteria){
        criteria.setIsDelete(0);
        return areaGoodsInfoMapper.toDto(areaGoodsInfoRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder)));
    }

    @Override
    @Transactional
    public AreaGoodsInfoDto findById(Integer areaGoodsInfoId) {
        AreaGoodsInfo areaGoodsInfo = areaGoodsInfoRepository.findById(areaGoodsInfoId).orElseGet(AreaGoodsInfo::new);
        ValidationUtil.isNull(areaGoodsInfo.getAreaGoodsInfoId(),"AreaGoodsInfo","areaGoodsInfoId",areaGoodsInfoId);
        return areaGoodsInfoMapper.toDto(areaGoodsInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AreaGoodsInfoDto create(AreaGoodsInfo resources) {
        if(areaGoodsInfoRepository.findByAreaGoodsInfoCode(resources.getAreaGoodsInfoCode()) != null){
            throw new EntityExistException(AreaGoodsInfo.class,"area_goods_info_code",resources.getAreaGoodsInfoCode());
        }
        if (StrUtil.isEmpty(resources.getCityCode())) {
            throw new BadRequestException("销售站点不能为空");
        }

        resources.setAreaGoodsInfoCode(StringUtils.generateDataUniqueCode());
        resources.setIsDelete(0);
        resources.setSales(0);
        resources.setActualSales(0);
        resources.setCreateTime(new Date());

        return areaGoodsInfoMapper.toDto(areaGoodsInfoRepository.save(resources));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(AreaGoodsInfo resources) {
        AreaGoodsInfo areaGoodsInfo = areaGoodsInfoRepository.findById(resources.getAreaGoodsInfoId()).orElseGet(AreaGoodsInfo::new);
        ValidationUtil.isNull( areaGoodsInfo.getAreaGoodsInfoId(),"AreaGoodsInfo","id",resources.getAreaGoodsInfoId());
        AreaGoodsInfo areaGoodsInfo1 = null;
        areaGoodsInfo1 = areaGoodsInfoRepository.findByAreaGoodsInfoCode(resources.getAreaGoodsInfoCode());
        if(areaGoodsInfo1 != null && !areaGoodsInfo1.getAreaGoodsInfoId().equals(areaGoodsInfo.getAreaGoodsInfoId())){
            throw new EntityExistException(AreaGoodsInfo.class,"area_goods_info_code",resources.getAreaGoodsInfoCode());
        }
        areaGoodsInfo.copy(resources);
        areaGoodsInfoRepository.save(areaGoodsInfo);
    }

    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer areaGoodsInfoId : ids) {
            areaGoodsInfoRepository.deleteById(areaGoodsInfoId);
        }
    }

    @Override
    public void download(List<AreaGoodsInfoDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (AreaGoodsInfoDto areaGoodsInfo : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("区域商品编码", areaGoodsInfo.getAreaGoodsInfoCode());
            map.put("商品编码", areaGoodsInfo.getGoodsInfoCode());
            map.put("城市编码", areaGoodsInfo.getCityCode());
            map.put("成本单价", areaGoodsInfo.getCostPrice());
            map.put("销售单价", areaGoodsInfo.getSalePrice());
            map.put("售价标签", areaGoodsInfo.getPriceLabel());
            map.put("商品状态", areaGoodsInfo.getStatus());
            map.put("商品库存", areaGoodsInfo.getStock());
            map.put("销量，可进行更改", areaGoodsInfo.getSales());
            map.put("实际销量", areaGoodsInfo.getActualSales());
            map.put("是否已删除", areaGoodsInfo.getIsDelete());
            map.put("创建时间", areaGoodsInfo.getCreateTime());
            map.put("更新时间", areaGoodsInfo.getUpdateTime());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }
}