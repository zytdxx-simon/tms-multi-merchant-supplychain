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

import me.zhengjie.db.entity.OrderAfterSaleEntity;
import me.zhengjie.modules.order.domain.OrderAfterSale;
import me.zhengjie.modules.order.service.dto.OrderAfterSaleDto;
import me.zhengjie.modules.order.service.dto.OrderAfterSaleQueryCriteria;
import org.springframework.data.domain.Pageable;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
* @website https://el-admin.vip
* @description 服务接口
* @author surjur
* @date 2021-12-10
**/
public interface OrderAfterSaleService {

    /**
    * 查询数据分页
    * @param criteria 条件
    * @param pageable 分页参数
    * @return Map<String,Object>
    */
    Map<String,Object> queryAll(OrderAfterSaleQueryCriteria criteria, Pageable pageable);

    /**
    * 查询所有数据不分页
    * @param criteria 条件参数
    * @return List<OrderAfterSaleDto>
    */
    List<OrderAfterSaleEntity> queryAll(OrderAfterSaleQueryCriteria criteria);

    /**
     * 根据ID查询
     * @param orderAfterSaleId ID
     * @return OrderAfterSaleDto
     */
    OrderAfterSaleDto findById(Integer orderAfterSaleId);

    /**
    * 创建
    * @param resources /
    * @return OrderAfterSaleDto
    */
    OrderAfterSaleDto create(OrderAfterSale resources);

    /**
    * 编辑
    * @param resources /
    */
    void update(OrderAfterSale resources);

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
    void download(List<OrderAfterSaleEntity> all, HttpServletResponse response) throws IOException;
}