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
package me.zhengjie.modules.electronic.service.impl;

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import me.zhengjie.modules.electronic.domain.ElectronicScaleTemplate;
import me.zhengjie.modules.electronic.repository.ElectronicScaleTemplateRepository;
import me.zhengjie.modules.electronic.service.ElectronicScaleTemplateService;
import me.zhengjie.modules.electronic.service.dto.ElectronicScaleTemplateDto;
import me.zhengjie.modules.electronic.service.dto.ElectronicScaleTemplateQueryCriteria;
import me.zhengjie.modules.electronic.service.mapstruct.ElectronicScaleTemplateMapper;
import me.zhengjie.utils.FileUtil;
import me.zhengjie.utils.PageUtil;
import me.zhengjie.utils.QueryHelp;
import me.zhengjie.utils.ValidationUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

/**
* @website https://el-admin.vip
* @description 服务实现
* @author Surjur
* @date 2022-03-07
**/
@Service
@RequiredArgsConstructor
public class ElectronicScaleTemplateServiceImpl implements ElectronicScaleTemplateService {

    private final ElectronicScaleTemplateRepository electronicScaleTemplateRepository;
    private final ElectronicScaleTemplateMapper electronicScaleTemplateMapper;

    @Override
    public Map<String,Object> queryAll(ElectronicScaleTemplateQueryCriteria criteria, Pageable pageable){
        Page<ElectronicScaleTemplate> page = electronicScaleTemplateRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder),pageable);
        page.getContent().forEach(entity -> {
            if (entity.getGoodsInfoType() == 2) {
                entity.setGoodsInfoName("【爆】" + entity.getGoodsInfoName());
            }
        });
        return PageUtil.toPage(page.map(electronicScaleTemplateMapper::toDto));
    }

    @Override
    public List<ElectronicScaleTemplateDto> queryAll(ElectronicScaleTemplateQueryCriteria criteria){
        List<ElectronicScaleTemplateDto> electronicScaleTemplateDtos = electronicScaleTemplateMapper.toDto(electronicScaleTemplateRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root, criteria, criteriaBuilder)));
        electronicScaleTemplateDtos.forEach(electronicScaleTemplateDto -> {
            if (electronicScaleTemplateDto.getGoodsInfoType() == 2) {
                electronicScaleTemplateDto.setGoodsInfoName("【爆】" + electronicScaleTemplateDto.getGoodsInfoName());
            }
        });

        return electronicScaleTemplateDtos;
    }

    @Override
    @Transactional
    public ElectronicScaleTemplateDto findById(Integer electronicScaleTemplateId) {
        ElectronicScaleTemplate electronicScaleTemplate = electronicScaleTemplateRepository.findById(electronicScaleTemplateId).orElseGet(ElectronicScaleTemplate::new);
        ValidationUtil.isNull(electronicScaleTemplate.getElectronicScaleTemplateId(),"ElectronicScaleTemplate","electronicScaleTemplateId",electronicScaleTemplateId);
        return electronicScaleTemplateMapper.toDto(electronicScaleTemplate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ElectronicScaleTemplateDto create(ElectronicScaleTemplate resources) {
        resources.setIsDelete(0);
        resources.setStatus(1);
        resources.setCreateTime(new Date());
        resources.setGoodsInfoPriceUnit("kg");
        String[] goodsNameArr = StrUtil.split(resources.getGoodsInfoName(), " ");
        resources.setGoodsInfoName(goodsNameArr[0]);

        return electronicScaleTemplateMapper.toDto(electronicScaleTemplateRepository.save(resources));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ElectronicScaleTemplate resources) {
        ElectronicScaleTemplate electronicScaleTemplate = electronicScaleTemplateRepository.findById(resources.getElectronicScaleTemplateId()).orElseGet(ElectronicScaleTemplate::new);
        ValidationUtil.isNull( electronicScaleTemplate.getElectronicScaleTemplateId(),"ElectronicScaleTemplate","id",resources.getElectronicScaleTemplateId());
        electronicScaleTemplate.copy(resources);
        String[] goodsNameArr = StrUtil.split(electronicScaleTemplate.getGoodsInfoName(), " ");
        electronicScaleTemplate.setGoodsInfoName(goodsNameArr[0]);
        electronicScaleTemplateRepository.save(electronicScaleTemplate);
    }

    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer electronicScaleTemplateId : ids) {
            electronicScaleTemplateRepository.deleteById(electronicScaleTemplateId);
        }
    }

    @Override
    public void download(List<ElectronicScaleTemplateDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (ElectronicScaleTemplateDto electronicScaleTemplate : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("编号", electronicScaleTemplate.getElectronicScaleCode());
            map.put("名称", electronicScaleTemplate.getGoodsInfoName());
            map.put("单价", electronicScaleTemplate.getGoodsInfoSalePrice());
            map.put("单位", 3);
            map.put("货号", electronicScaleTemplate.getGoodsInfoType() + electronicScaleTemplate.getGoodsInfoId());
            list.add(map);
        }
        FileUtil.downloadExcelAsXls(list, response);
    }
}