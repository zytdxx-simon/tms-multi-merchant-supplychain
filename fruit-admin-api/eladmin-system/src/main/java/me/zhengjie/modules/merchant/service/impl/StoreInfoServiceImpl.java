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
package me.zhengjie.modules.merchant.service.impl;

import cn.hutool.core.date.DateUtil;
import lombok.RequiredArgsConstructor;
import me.zhengjie.db.entity.StoreInfoEntity;
import me.zhengjie.exception.EntityExistException;
import me.zhengjie.modules.merchant.domain.StoreInfo;
import me.zhengjie.modules.merchant.repository.StoreInfoRepository;
import me.zhengjie.modules.merchant.service.StoreInfoService;
import me.zhengjie.modules.merchant.service.dto.StoreInfoDto;
import me.zhengjie.modules.merchant.service.dto.StoreInfoQueryCriteria;
import me.zhengjie.modules.merchant.service.mapstruct.StoreInfoMapper;
import me.zhengjie.utils.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
* @website https://el-admin.vip
* @description 服务实现
* @author zhangyt
* @date 2021-12-08
**/
@Service
@RequiredArgsConstructor
public class StoreInfoServiceImpl implements StoreInfoService {

    private final StoreInfoRepository storeInfoRepository;
    private final StoreInfoMapper storeInfoMapper;

    @Resource
    private me.zhengjie.db.mapper.StoreInfoMapper storeInfoMapperCommon;

    @Override
    public Map<String,Object> queryCustomer(Integer days, String createTime, Pageable pageable){
        //只返回审核通过的店
        //criteria.setAuditStatus(2); // 写在查询语句里面
        //Page<StoreInfo> page = storeInfoRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder),pageable);
       // List<StoreInfoEntity> list = storeInfoMapper.queryCustomerNoOrder();
        //Page<StoreInfoDto> p= page.map(storeInfoMapper::toDto);
        //如果createTime 没有值，则用days来计算
        String startTime ="",endTime="";
        if(createTime!=null && (!createTime.trim().equals(""))){
            //有值，则是按照这个，createTime的值是：2023-01-01 00:00:00,2023-02-09 23:59:59，用,号分割
            String[] strArr = createTime.split(",");
            if(strArr!=null && strArr.length>=2){
             startTime = strArr[0];
             endTime = strArr[1];
            }
        }else if(days!=null){
            java.util.Date d = new java.util.Date();
            java.util.Date sDay = DateUtil.offsetDay(d,-(days-1)); // 因为要算今天，所以倒推days-1天
            startTime = DateUtil.format(sDay,"yyyy-MM-dd")+" 00:00:01";
            endTime = DateUtil.format(d,"yyyy-MM-dd")+" 23:59:59";
        }else{
            //返回空
            return  null;
        }
        List<StoreInfoEntity> storeList = storeInfoMapperCommon.queryCustomerNoOrder(startTime,endTime);
        List<StoreInfoEntity> storeListPage = PageUtil.toPage(pageable.getPageNumber(),pageable.getPageSize(),storeList);
        Map<String,Object> map = new LinkedHashMap<>(2);
        map.put("content",storeListPage);
        map.put("totalElements",storeListPage.size());
        return map;
    }

    @Override
    public Map<String,Object> queryAll(StoreInfoQueryCriteria criteria, Pageable pageable){
        //只返回审核通过的店
        criteria.setAuditStatus(2);
        Page<StoreInfo> page = storeInfoRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder),pageable);
        Page<StoreInfoDto> p= page.map(storeInfoMapper::toDto);
        return PageUtil.toPage(p);
    }

    @Override
    public List<StoreInfoDto> queryAll(StoreInfoQueryCriteria criteria){
        //只返回审核通过的店
        criteria.setAuditStatus(2);
        return storeInfoMapper.toDto(storeInfoRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder)));
    }

    @Override
    @Transactional
    public StoreInfoDto findById(Integer storeInfoId) {
        StoreInfo storeInfo = storeInfoRepository.findById(storeInfoId).orElseGet(StoreInfo::new);
        ValidationUtil.isNull(storeInfo.getStoreInfoId(),"StoreInfo","storeInfoId",storeInfoId);
        return storeInfoMapper.toDto(storeInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StoreInfoDto create(StoreInfo resources) {
        if(storeInfoRepository.findByStoreInfoCode(resources.getStoreInfoCode()) != null){
            throw new EntityExistException(StoreInfo.class,"store_info_code",resources.getStoreInfoCode());
        }
        return storeInfoMapper.toDto(storeInfoRepository.save(resources));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(StoreInfo resources) {
        StoreInfo storeInfo = storeInfoRepository.findById(resources.getStoreInfoId()).orElseGet(StoreInfo::new);
        ValidationUtil.isNull( storeInfo.getStoreInfoId(),"StoreInfo","id",resources.getStoreInfoId());
        StoreInfo storeInfo1 = null;
        storeInfo1 = storeInfoRepository.findByStoreInfoCode(resources.getStoreInfoCode());
        if(storeInfo1 != null && !storeInfo1.getStoreInfoId().equals(storeInfo.getStoreInfoId())){
            throw new EntityExistException(StoreInfo.class,"store_info_code",resources.getStoreInfoCode());
        }
        storeInfo.copy(resources);
        storeInfoRepository.save(storeInfo);
    }

    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer storeInfoId : ids) {
            storeInfoRepository.deleteById(storeInfoId);
        }
    }

    @Override
    public void download(List<StoreInfoDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (StoreInfoDto storeInfo : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("门店编号", storeInfo.getStoreInfoCode());
            map.put("门店名称", storeInfo.getStoreName());
            map.put("店铺联系手机号", storeInfo.getContactPhone());
            map.put("店铺联系人", storeInfo.getContactName());
            map.put("门店地址", storeInfo.getProvince() + storeInfo.getCity() + storeInfo.getRegion() + storeInfo.getAddress());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }
}