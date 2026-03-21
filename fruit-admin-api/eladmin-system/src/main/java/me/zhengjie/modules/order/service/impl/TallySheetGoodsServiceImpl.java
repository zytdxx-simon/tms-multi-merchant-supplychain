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
package me.zhengjie.modules.order.service.impl;

import lombok.RequiredArgsConstructor;
import me.zhengjie.modules.order.domain.TallySheetGoods;
import me.zhengjie.modules.order.repository.TallySheetGoodsRepository;
import me.zhengjie.modules.order.service.TallySheetGoodsService;
import me.zhengjie.modules.order.service.dto.TallySheetGoodsDto;
import me.zhengjie.modules.order.service.dto.TallySheetGoodsQueryCriteria;
import me.zhengjie.modules.order.service.mapstruct.TallySheetGoodsMapper;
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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
* @website https://el-admin.vip
* @description 服务实现
* @author surjur
* @date 2021-12-10
**/
@Service
@RequiredArgsConstructor
public class TallySheetGoodsServiceImpl implements TallySheetGoodsService {

    private final TallySheetGoodsRepository tallySheetGoodsRepository;
    private final TallySheetGoodsMapper tallySheetGoodsMapper;

    @Override
    public Map<String,Object> queryAll(TallySheetGoodsQueryCriteria criteria, Pageable pageable){
        Page<TallySheetGoods> page = tallySheetGoodsRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder),pageable);
        return PageUtil.toPage(page.map(tallySheetGoodsMapper::toDto));
    }

    @Override
    public List<TallySheetGoodsDto> queryAll(TallySheetGoodsQueryCriteria criteria){
        return tallySheetGoodsMapper.toDto(tallySheetGoodsRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder)));
    }

    @Override
    @Transactional
    public TallySheetGoodsDto findById(Integer tallySheetGoodsId) {
        TallySheetGoods tallySheetGoods = tallySheetGoodsRepository.findById(tallySheetGoodsId).orElseGet(TallySheetGoods::new);
        ValidationUtil.isNull(tallySheetGoods.getTallySheetGoodsId(),"TallySheetGoods","tallySheetGoodsId",tallySheetGoodsId);
        return tallySheetGoodsMapper.toDto(tallySheetGoods);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TallySheetGoodsDto create(TallySheetGoods resources) {
        return tallySheetGoodsMapper.toDto(tallySheetGoodsRepository.save(resources));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(TallySheetGoods resources) {
        TallySheetGoods tallySheetGoods = tallySheetGoodsRepository.findById(resources.getTallySheetGoodsId()).orElseGet(TallySheetGoods::new);
        ValidationUtil.isNull( tallySheetGoods.getTallySheetGoodsId(),"TallySheetGoods","id",resources.getTallySheetGoodsId());
        tallySheetGoods.copy(resources);
        tallySheetGoodsRepository.save(tallySheetGoods);
    }

    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer tallySheetGoodsId : ids) {
            tallySheetGoodsRepository.deleteById(tallySheetGoodsId);
        }
    }

    @Override
    public void download(List<TallySheetGoodsDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (TallySheetGoodsDto tallySheetGoods : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("理货单编号", tallySheetGoods.getTallSheetCode());
            map.put("json数据：{\"orderNo\":\"123\",\"remark\":\"123\"}", tallySheetGoods.getRelatedOrderNo());
            map.put("门店编号", tallySheetGoods.getStoreInfoCode());
            map.put("商品类型 area区域商品 activity活动商品", tallySheetGoods.getGoodsType());
            map.put("商品编号", tallySheetGoods.getGoodsInfoCode());
            map.put("商品名字", tallySheetGoods.getGoodsName());
            map.put("商品主图", tallySheetGoods.getGoodsImg());
            map.put("商品原始价格，目前针对活动商品", tallySheetGoods.getOriginalSalePrice());
            map.put("销售单价", tallySheetGoods.getSalePrice());
            map.put("单价单位", tallySheetGoods.getPriceUnit());
            map.put("售价单位", tallySheetGoods.getSellUnit());
            map.put("预估重量/数量", tallySheetGoods.getForecastWeight());
            map.put("实际重量/数量", tallySheetGoods.getActualWeight());
            map.put("商品数量", tallySheetGoods.getGoodsNum());
            map.put("预估总金额", tallySheetGoods.getForecastTotalAmount());
            map.put("预估优惠总金额", tallySheetGoods.getForecastDiscountAmount());
            map.put("预估实付总金额", tallySheetGoods.getForecastRealPayAmount());
            map.put("实际优惠总金额", tallySheetGoods.getActualDiscountAmount());
            map.put("实际实付总金额", tallySheetGoods.getActualRealPayAmount());
            map.put("实际总金额", tallySheetGoods.getActualTotalAmount());
            map.put("商品规格", tallySheetGoods.getSpecification());
            map.put("创建时间", tallySheetGoods.getCreateTime());
            map.put("更新时间", tallySheetGoods.getUpdateTime());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }
}