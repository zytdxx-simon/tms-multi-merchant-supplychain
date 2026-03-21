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
package me.zhengjie.modules.apply.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import lombok.RequiredArgsConstructor;
import me.zhengjie.cache.UserRedisCache;
import me.zhengjie.db.dto.UserDTO;
import me.zhengjie.exception.EntityExistException;
import me.zhengjie.modules.apply.repository.ApplyRepository;
import me.zhengjie.modules.apply.service.ApplyService;
import me.zhengjie.modules.apply.service.dto.ApplyDto;
import me.zhengjie.modules.apply.service.dto.ApplyModifyDto;
import me.zhengjie.modules.apply.service.dto.ApplyQueryCriteria;
import me.zhengjie.modules.apply.service.mapstruct.ApplyMapper;
import me.zhengjie.modules.merchant.domain.StoreInfo;
import me.zhengjie.utils.FileUtil;
import me.zhengjie.utils.PageUtil;
import me.zhengjie.utils.QueryHelp;
import me.zhengjie.utils.ValidationUtil;
import me.zhengjie.utils.enums.Channel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

/**
 * @author surjur
 * @website https://el-admin.vip
 * @description 服务实现
 * @date 2021-12-07
 **/
@Service
@RequiredArgsConstructor
public class ApplyServiceImpl implements ApplyService {

    private final ApplyRepository applyRepository;
    private final ApplyMapper applyMapper;

    @Resource
    private UserRedisCache userRedisCache;

    @Override
    public Map<String, Object> queryAll(ApplyQueryCriteria criteria, Pageable pageable) {
        Page<StoreInfo> page = applyRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root, criteria, criteriaBuilder), pageable);
        return PageUtil.toPage(page.map(applyMapper::toDto));
    }

    @Override
    public List<ApplyDto> queryAll(ApplyQueryCriteria criteria) {
        return applyMapper.toDto(applyRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root, criteria, criteriaBuilder)));
    }

    @Override
    @Transactional
    public ApplyDto findById(Integer storeInfoId) {
        StoreInfo storeInfo = applyRepository.findById(storeInfoId).orElseGet(StoreInfo::new);
        ValidationUtil.isNull(storeInfo.getStoreInfoId(), "StoreInfo", "storeInfoId", storeInfoId);
        return applyMapper.toDto(storeInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApplyDto create(StoreInfo resources) {
        if (applyRepository.findByStoreInfoCode(resources.getStoreInfoCode()) != null) {
            throw new EntityExistException(StoreInfo.class, "store_info_code", resources.getStoreInfoCode());
        }
        return applyMapper.toDto(applyRepository.save(resources));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ApplyModifyDto resources) {
        StoreInfo storeInfo = applyRepository.findById(resources.getStoreInfoId()).orElseGet(StoreInfo::new);
        ValidationUtil.isNull(storeInfo.getStoreInfoId(), "StoreInfo", "id", resources.getStoreInfoId());
        StoreInfo storeInfo1 = null;
        storeInfo1 = applyRepository.findByStoreInfoCode(resources.getStoreInfoCode());
        if (storeInfo1 != null && !storeInfo1.getStoreInfoId().equals(storeInfo.getStoreInfoId())) {
            throw new EntityExistException(StoreInfo.class, "store_info_code", resources.getStoreInfoCode());
        }
        BeanUtil.copyProperties(resources, storeInfo, CopyOptions.create().setIgnoreNullValue(true));
        if (resources.getAuditStatus() == 2) {
            storeInfo.setApprovedTime(new Date());
        }
        if (resources.getAuditStatus() == 3) {
            storeInfo.setAuditFailureTime(new Date());
        }
        applyRepository.save(storeInfo);

        UserDTO userDTO = new UserDTO();
        userDTO.setUserInfoCode(storeInfo1.getMerchantInfoCode()).setChannel(Channel.WECHAT_MINI_PROGRAM.getValue());
        userRedisCache.deleteUserId(userDTO);
    }

    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer storeInfoId : ids) {
            applyRepository.deleteById(storeInfoId);
        }
    }

    @Override
    public void download(List<ApplyDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (ApplyDto storeInfo : all) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("门店编码", storeInfo.getStoreInfoCode());
            map.put("申请单号", storeInfo.getApplyCode());
            map.put("门店名称", storeInfo.getStoreName());
            map.put("商户编号", storeInfo.getMerchantInfoCode());
            map.put("省", storeInfo.getProvince());
            map.put("市", storeInfo.getCity());
            map.put("市code", storeInfo.getCityCode());
            map.put("区", storeInfo.getRegion());
            map.put("详细地址", storeInfo.getAddress());
            map.put("店铺联系手机号", storeInfo.getContactPhone());
            map.put("店铺联系人", storeInfo.getContactName());
            map.put("店铺logo图", storeInfo.getLogo());
            map.put("店铺门头图", storeInfo.getShopImage());
            map.put("申请状态", storeInfo.getAuditStatus());
            map.put("审核失败原因", storeInfo.getAuditReason());
            map.put(" 1已上线 2未上线", storeInfo.getStatus());
            map.put("经度", storeInfo.getLon());
            map.put("纬度", storeInfo.getLat());
            map.put("备注", storeInfo.getRemark());
            map.put("提交申请时间", storeInfo.getApplyTime());
            map.put("通过时间", storeInfo.getApprovedTime());
            map.put("创建时间", storeInfo.getCreateTime());
            map.put("更新时间", storeInfo.getUpdateTime());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }
}