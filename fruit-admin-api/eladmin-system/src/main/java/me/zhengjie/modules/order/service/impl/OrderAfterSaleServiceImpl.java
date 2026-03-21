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

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import me.zhengjie.db.dao.OrderAfterSaleDao;
import me.zhengjie.db.dto.OrderAfterSaleQueryDto;
import me.zhengjie.db.entity.OrderAfterSaleEntity;
import me.zhengjie.enums.OrderAfterSaleStatusEnum;
import me.zhengjie.enums.OrderAfterSaleTypeEnum;
import me.zhengjie.modules.order.domain.OrderAfterSale;
import me.zhengjie.modules.order.repository.OrderAfterSaleRepository;
import me.zhengjie.modules.order.service.OrderAfterSaleService;
import me.zhengjie.modules.order.service.dto.OrderAfterSaleDto;
import me.zhengjie.modules.order.service.dto.OrderAfterSaleQueryCriteria;
import me.zhengjie.modules.order.service.mapstruct.OrderAfterSaleMapper;
import me.zhengjie.utils.FileUtil;
import me.zhengjie.utils.PageUtil;
import me.zhengjie.utils.ValidationUtil;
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
* @date 2021-12-10
**/
@Service
@RequiredArgsConstructor
public class OrderAfterSaleServiceImpl implements OrderAfterSaleService {

    private final OrderAfterSaleRepository orderAfterSaleRepository;
    private final OrderAfterSaleMapper orderAfterSaleMapper;

    @Resource
    private OrderAfterSaleDao orderAfterSaleDao;

    @Resource
    private me.zhengjie.db.mapper.OrderAfterSaleMapper orderAfterSaleMapperCommon;

    @Override
    public Map<String,Object> queryAll(OrderAfterSaleQueryCriteria criteria, Pageable pageable){
        if (ObjectUtil.isNotNull(criteria.getCreateTime()) &&  criteria.getCreateTime().size() > 0) {
            criteria.setCreateTimeStart(criteria.getCreateTime().get(0)).setCreateTimeEnd(criteria.getCreateTime().get(1));
        }
        Page<OrderAfterSaleEntity> list = orderAfterSaleMapperCommon.list(
                new Page<>(Convert.toLong(pageable.getPageNumber() + 1), Convert.toLong(pageable.getPageSize())),
                BeanUtil.toBean(criteria, OrderAfterSaleQueryDto.class)
        );

        return PageUtil.toPage(list.getRecords(), orderAfterSaleMapperCommon.countOrderAfterSale(BeanUtil.toBean(criteria, OrderAfterSaleQueryDto.class)));
    }

    @Override
    public List<OrderAfterSaleEntity> queryAll(OrderAfterSaleQueryCriteria criteria){
        if (ObjectUtil.isNotNull(criteria.getCreateTime()) &&  criteria.getCreateTime().size() > 0) {
            criteria.setCreateTimeStart(criteria.getCreateTime().get(0)).setCreateTimeEnd(criteria.getCreateTime().get(1));
        }
        Page<OrderAfterSaleEntity> list = orderAfterSaleMapperCommon.list(
                new Page<>(Convert.toLong(1L), Convert.toLong(1000000L)),
                BeanUtil.toBean(criteria, OrderAfterSaleQueryDto.class)
        );

        return list.getRecords();
    }

    @Override
    public OrderAfterSaleDto findById(Integer orderAfterSaleId) {
        OrderAfterSaleEntity one = orderAfterSaleDao.lambdaQuery().eq(OrderAfterSaleEntity::getOrderAfterSaleId, orderAfterSaleId).one();
        return orderAfterSaleMapper.toDto(BeanUtil.toBean(one, OrderAfterSale.class));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderAfterSaleDto create(OrderAfterSale resources) {
        return orderAfterSaleMapper.toDto(orderAfterSaleRepository.save(resources));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(OrderAfterSale resources) {
        OrderAfterSale orderAfterSale = orderAfterSaleRepository.findById(resources.getOrderAfterSaleId()).orElseGet(OrderAfterSale::new);
        ValidationUtil.isNull( orderAfterSale.getOrderAfterSaleId(),"OrderAfterSale","id",resources.getOrderAfterSaleId());
        orderAfterSale.copy(resources);
        orderAfterSaleRepository.save(orderAfterSale);
    }

    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer orderAfterSaleId : ids) {
            orderAfterSaleRepository.deleteById(orderAfterSaleId);
        }
    }

    @Override
    public void download(List<OrderAfterSaleEntity> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OrderAfterSaleEntity orderAfterSale : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("售后编号", orderAfterSale.getOrderAfterSaleCode());
            map.put("订单编号", orderAfterSale.getOrderNo());
            map.put("售后商品名称", orderAfterSale.getGoodsName());
            OrderAfterSaleTypeEnum orderAfterSaleTypeEnum = OrderAfterSaleTypeEnum.getByValue(orderAfterSale.getType());
            map.put("退货方式", orderAfterSaleTypeEnum.getTypeChinese());
            map.put("退货数量", orderAfterSale.getRefundNum());
            map.put("预估退款金额", orderAfterSale.getForecastRefundMoney());
            map.put("退款时间", orderAfterSale.getRefundTime());
            OrderAfterSaleStatusEnum orderAfterSaleStatusEnum = OrderAfterSaleStatusEnum.getByValue(orderAfterSale.getStatus());
            map.put("退货状态", orderAfterSaleStatusEnum.getTypeChinese());
            map.put("退款原因", orderAfterSale.getRefundReason());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response, "售后维权 " + DateUtil.now());
    }
}