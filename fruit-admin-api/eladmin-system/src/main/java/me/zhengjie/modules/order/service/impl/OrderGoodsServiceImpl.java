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
import me.zhengjie.modules.order.domain.OrderGoods;
import me.zhengjie.modules.order.repository.OrderGoodsRepository;
import me.zhengjie.modules.order.service.OrderGoodsService;
import me.zhengjie.modules.order.service.dto.OrderGoodsDto;
import me.zhengjie.modules.order.service.dto.OrderGoodsQueryCriteria;
import me.zhengjie.modules.order.service.mapstruct.OrderGoodsMapper;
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
* @date 2021-12-09
**/
@Service
@RequiredArgsConstructor
public class OrderGoodsServiceImpl implements OrderGoodsService {

    private final OrderGoodsRepository orderGoodsRepository;
    private final OrderGoodsMapper orderGoodsMapper;

    @Override
    public Map<String,Object> queryAll(OrderGoodsQueryCriteria criteria, Pageable pageable){
        Page<OrderGoods> page = orderGoodsRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder),pageable);
        return PageUtil.toPage(page.map(orderGoodsMapper::toDto));
    }

    @Override
    public List<OrderGoodsDto> queryAll(OrderGoodsQueryCriteria criteria){
        return orderGoodsMapper.toDto(orderGoodsRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder)));
    }

    @Override
    @Transactional
    public OrderGoodsDto findById(Integer orderGoodsId) {
        OrderGoods orderGoods = orderGoodsRepository.findById(orderGoodsId).orElseGet(OrderGoods::new);
        ValidationUtil.isNull(orderGoods.getOrderGoodsId(),"OrderGoods","orderGoodsId",orderGoodsId);
        return orderGoodsMapper.toDto(orderGoods);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderGoodsDto create(OrderGoods resources) {
        return orderGoodsMapper.toDto(orderGoodsRepository.save(resources));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(OrderGoods resources) {
        OrderGoods orderGoods = orderGoodsRepository.findById(resources.getOrderGoodsId()).orElseGet(OrderGoods::new);
        ValidationUtil.isNull( orderGoods.getOrderGoodsId(),"OrderGoods","id",resources.getOrderGoodsId());
        orderGoods.copy(resources);
        orderGoodsRepository.save(orderGoods);
    }

    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer orderGoodsId : ids) {
            orderGoodsRepository.deleteById(orderGoodsId);
        }
    }

    @Override
    public void download(List<OrderGoodsDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OrderGoodsDto orderGoods : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("订单号", orderGoods.getOrderNo());
            map.put("门店编号", orderGoods.getStoreInfoCode());
            map.put("理货单编码", orderGoods.getTallySheetCode());
            map.put("商品类型 area区域商品 activity活动商品", orderGoods.getGoodsType());
            map.put("商品编号", orderGoods.getGoodsInfoCode());
            map.put("商品名字", orderGoods.getGoodsName());
            map.put("商品主图", orderGoods.getGoodsImg());
            map.put("商品原始价格，目前针对活动商品", orderGoods.getOriginalSalePrice());
            map.put("销售单价", orderGoods.getSalePrice());
            map.put("单价单位", orderGoods.getPriceUnit());
            map.put("售价单位", orderGoods.getSellUnit());
            map.put("预估重量/数量", orderGoods.getForecastWeight());
            map.put("商品数量", orderGoods.getGoodsNum());
            map.put("预估总金额", orderGoods.getForecastTotalAmount());
            map.put("预估优惠总金额", orderGoods.getForecastDiscountAmount());
            map.put("预估实付总金额", orderGoods.getForecastRealPayAmount());
            map.put("商品规格", orderGoods.getSpecification());
            map.put("1正常 2已退款", orderGoods.getStatus());
            map.put("创建时间", orderGoods.getCreateTime());
            map.put("更新时间", orderGoods.getUpdateTime());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }
}