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
package me.zhengjie.modules.supplier.service.impl;

import me.zhengjie.modules.supplier.domain.SupplierInfo;
import me.zhengjie.utils.*;
import lombok.RequiredArgsConstructor;
import me.zhengjie.modules.supplier.repository.SupplierInfoRepository;
import me.zhengjie.modules.supplier.service.SupplierInfoService;
import me.zhengjie.modules.supplier.service.dto.SupplierInfoDto;
import me.zhengjie.modules.supplier.service.dto.SupplierInfoQueryCriteria;
import me.zhengjie.modules.supplier.service.mapstruct.SupplierInfoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.LinkedHashMap;

/**
* @website https://el-admin.vip
* @description 服务实现
* @author zhangyt
* @date 2022-12-16
**/
@Service
@RequiredArgsConstructor
public class SupplierInfoServiceImpl implements SupplierInfoService {

    private final SupplierInfoRepository supplierInfoRepository;
    private final SupplierInfoMapper supplierInfoMapper;

    @Override
    public Map<String,Object> queryAll(SupplierInfoQueryCriteria criteria, Pageable pageable){
        Page<SupplierInfo> page = supplierInfoRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder),pageable);
        return PageUtil.toPage(page.map(supplierInfoMapper::toDto));
    }

    @Override
    public List<SupplierInfoDto> queryAll(SupplierInfoQueryCriteria criteria){
        return supplierInfoMapper.toDto(supplierInfoRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder)));
    }

    @Override
    @Transactional
    public SupplierInfoDto findById(Integer supplierId) {
        SupplierInfo supplierInfo = supplierInfoRepository.findById(supplierId).orElseGet(SupplierInfo::new);
        ValidationUtil.isNull(supplierInfo.getSupplierId(),"SupplierInfo","supplierId",supplierId);
        return supplierInfoMapper.toDto(supplierInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SupplierInfoDto create(SupplierInfo resources) {
        //自动生成code
        String autoCode = "s"+StringUtils.generateDataUniqueCode();
        resources.setSupplierCode(autoCode);
        return supplierInfoMapper.toDto(supplierInfoRepository.save(resources));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SupplierInfo resources) {
        SupplierInfo supplierInfo = supplierInfoRepository.findById(resources.getSupplierId()).orElseGet(SupplierInfo::new);
        ValidationUtil.isNull( supplierInfo.getSupplierId(),"SupplierInfo","id",resources.getSupplierId());
        supplierInfo.copy(resources);
        supplierInfoRepository.save(supplierInfo);
    }

    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer supplierId : ids) {
            supplierInfoRepository.deleteById(supplierId);
        }
    }

    @Override
    public void download(List<SupplierInfoDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (SupplierInfoDto supplierInfo : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("供应商编码", supplierInfo.getSupplierCode());
            map.put("供应商名称", supplierInfo.getSupplierName());
            map.put("地址", supplierInfo.getSupplierAddress());
            map.put("联系人", supplierInfo.getSupplierLinkman());
            map.put("联系电话", supplierInfo.getSupplierLinkmobile());
            map.put("供应商类型", supplierInfo.getSupplierType());
            map.put("供应商全名", supplierInfo.getSupplierFullname());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }
}