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
import me.zhengjie.db.dao.StoreInfoDao;
import me.zhengjie.db.entity.StoreInfoEntity;
import me.zhengjie.exception.EntityExistException;
import me.zhengjie.modules.merchant.domain.MerchantInfo;
import me.zhengjie.modules.merchant.repository.MerchantInfoRepository;
import me.zhengjie.modules.merchant.service.MerchantInfoService;
import me.zhengjie.modules.merchant.service.dto.MerchantInfoDto;
import me.zhengjie.modules.merchant.service.dto.MerchantInfoQueryCriteria;
import me.zhengjie.modules.merchant.service.mapstruct.MerchantInfoMapper;
import me.zhengjie.utils.FileUtil;
import me.zhengjie.utils.PageUtil;
import me.zhengjie.utils.QueryHelp;
import me.zhengjie.utils.ValidationUtil;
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
* @author surjur
* @date 2021-12-08
**/
@Service
@RequiredArgsConstructor
public class MerchantInfoServiceImpl implements MerchantInfoService {

    private final MerchantInfoRepository merchantInfoRepository;
    private final MerchantInfoMapper merchantInfoMapper;

    @Resource
    private StoreInfoDao storeInfoDao;

    @Override
    public Map<String,Object> queryAll(MerchantInfoQueryCriteria criteria, Pageable pageable){
        Page<MerchantInfo> page = merchantInfoRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder),pageable);
        return PageUtil.toPage(page.map(merchantInfoMapper::toDto));
    }

    @Override
    public List<MerchantInfoDto> queryAll(MerchantInfoQueryCriteria criteria){
        return merchantInfoMapper.toDto(merchantInfoRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder)));
    }

    @Override
    @Transactional
    public MerchantInfoDto findById(Integer merchantInfoId) {
        MerchantInfo merchantInfo = merchantInfoRepository.findById(merchantInfoId).orElseGet(MerchantInfo::new);
        ValidationUtil.isNull(merchantInfo.getMerchantInfoId(),"MerchantInfo","merchantInfoId",merchantInfoId);
        MerchantInfoDto merchantInfoDto = merchantInfoMapper.toDto(merchantInfo);

        //查询有多少门店
        Integer count = storeInfoDao.lambdaQuery()
                .eq(StoreInfoEntity::getMerchantInfoCode, merchantInfoDto.getMerchantInfoCode())
                .eq(StoreInfoEntity::getAuditStatus, 2)
                .count();
        merchantInfoDto.setStoreCount(count);

        return merchantInfoDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MerchantInfoDto create(MerchantInfo resources) {
        if(merchantInfoRepository.findByMerchantInfoCode(resources.getMerchantInfoCode()) != null){
            throw new EntityExistException(MerchantInfo.class,"merchant_info_code",resources.getMerchantInfoCode());
        }
        if(merchantInfoRepository.findByUserInfoCode(resources.getUserInfoCode()) != null){
            throw new EntityExistException(MerchantInfo.class,"user_info_code",resources.getUserInfoCode());
        }
        return merchantInfoMapper.toDto(merchantInfoRepository.save(resources));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(MerchantInfo resources) {
        MerchantInfo merchantInfo = merchantInfoRepository.findById(resources.getMerchantInfoId()).orElseGet(MerchantInfo::new);
        ValidationUtil.isNull( merchantInfo.getMerchantInfoId(),"MerchantInfo","id",resources.getMerchantInfoId());
        MerchantInfo merchantInfo1 = null;
        merchantInfo1 = merchantInfoRepository.findByMerchantInfoCode(resources.getMerchantInfoCode());
        if(merchantInfo1 != null && !merchantInfo1.getMerchantInfoId().equals(merchantInfo.getMerchantInfoId())){
            throw new EntityExistException(MerchantInfo.class,"merchant_info_code",resources.getMerchantInfoCode());
        }
        merchantInfo1 = merchantInfoRepository.findByUserInfoCode(resources.getUserInfoCode());
        if(merchantInfo1 != null && !merchantInfo1.getMerchantInfoId().equals(merchantInfo.getMerchantInfoId())){
            throw new EntityExistException(MerchantInfo.class,"user_info_code",resources.getUserInfoCode());
        }
        merchantInfo.copy(resources);
        merchantInfoRepository.save(merchantInfo);
    }

    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer merchantInfoId : ids) {
            merchantInfoRepository.deleteById(merchantInfoId);
        }
    }

    @Override
    public void download(List<MerchantInfoDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (MerchantInfoDto merchantInfo : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("商户编号", merchantInfo.getMerchantInfoCode());
            map.put("登录账号", merchantInfo.getLoginAccount());
            map.put("姓名", merchantInfo.getMerchantName());
            map.put("联系电话", merchantInfo.getMerchantPhone());
            map.put("创建时间", merchantInfo.getCreateTime());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response, "在籍商户 " + DateUtil.now());
    }
}