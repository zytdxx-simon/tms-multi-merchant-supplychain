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
package me.zhengjie.modules.order.service;

import me.zhengjie.db.dto.OrderInfoWithGoodsInfoDto;
import me.zhengjie.modules.order.domain.OrderInfo;
import me.zhengjie.modules.order.request.AccordRefundRequest;
import me.zhengjie.modules.order.service.dto.OrderInfoDto;
import me.zhengjie.modules.order.service.dto.OrderInfoQueryCriteria;
import org.springframework.data.domain.Pageable;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
* @website https://el-admin.vip
* @description 服务接口
* @author surjur
* @date 2021-12-09
**/
public interface OrderInfoService {

    /**
    * 查询数据分页
    * @param criteria 条件
    * @param pageable 分页参数
    * @return Map<String,Object>
    */
    Map<String,Object> queryAll(OrderInfoQueryCriteria criteria, Pageable pageable);

    /**
    * 查询所有数据不分页
    * @param criteria 条件参数
    * @return List<OrderInfoDto>
    */
    List<OrderInfoWithGoodsInfoDto> queryAll(OrderInfoQueryCriteria criteria);

    /**
     * 根据ID查询
     * @param orderInfoId ID
     * @return OrderInfoDto
     */
    OrderInfoWithGoodsInfoDto findById(Integer orderInfoId);

    /**
     * 根据CODE查询
     * @param orderInfoCode ID
     * @return OrderInfoDto
     */
    OrderInfoWithGoodsInfoDto findByCode(String orderInfoCode);

    /**
    * 创建
    * @param resources /
    * @return OrderInfoDto
    */
    OrderInfoDto create(OrderInfo resources);

    /**
    * 编辑
    * @param resources /
    */
    void update(OrderInfo resources);

    /**
    * 多选删除
    * @param ids /
    */
    void deleteAll(Integer[] ids);

    /**
    * 导出数据
    * @param all 待导出的数据
    * @param response /
    * @throws IOException /
    */
    void download(List<OrderInfoWithGoodsInfoDto> all, HttpServletResponse response) throws IOException;

    /**
     * 商品库存释放和销量扣减
     * @param orderNo
     */
    void goodsStockFreeAndSaleSub(String orderNo);

    /**
     * 售后退款
     * @param accordRefundRequest
     */
    void accordRefund(AccordRefundRequest accordRefundRequest);
}