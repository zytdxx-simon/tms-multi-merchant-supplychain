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
package me.zhengjie.modules.order.rest;

import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.Log;
import me.zhengjie.db.entity.OrderAfterSaleEntity;
import me.zhengjie.modules.order.domain.OrderAfterSale;
import me.zhengjie.modules.order.service.OrderAfterSaleService;
import me.zhengjie.modules.order.service.dto.OrderAfterSaleDto;
import me.zhengjie.modules.order.service.dto.OrderAfterSaleQueryCriteria;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
* @website https://el-admin.vip
* @author surjur
* @date 2021-12-10
**/
@RestController
@RequiredArgsConstructor
@Api(tags = "售后维权管理")
@RequestMapping("/api/orderAfterSale")
public class OrderAfterSaleController {

    private final OrderAfterSaleService orderAfterSaleService;

    @Log("导出数据")
    @ApiOperation("导出数据")
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('orderAfterSale:list')")
    public void download(HttpServletResponse response, OrderAfterSaleQueryCriteria criteria) throws IOException {
        orderAfterSaleService.download(orderAfterSaleService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("查询订单售后")
    @ApiOperation("售后维权列表")
    @ApiResponses({@ApiResponse(code = 200, message = "", response = OrderAfterSaleEntity.class)})
    @PreAuthorize("@el.check('orderAfterSale:list')")
    public ResponseEntity<Object> query(OrderAfterSaleQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(orderAfterSaleService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @GetMapping("/detail")
    @Log("查询订单售后")
    @ApiOperation("售后详情")
    @ApiImplicitParam(name = "orderAfterSaleId", value = "售后ID")
    @ApiResponses({@ApiResponse(code = 200, message = "", response = OrderAfterSaleDto.class)})
    @PreAuthorize("@el.check('orderAfterSale:detail')")
    public ResponseEntity<Object> detail(Integer orderAfterSaleId){
        return new ResponseEntity<>(orderAfterSaleService.findById(orderAfterSaleId),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增订单售后")
    @ApiOperation(value = "新增订单售后", hidden = true)
    @PreAuthorize("@el.check('orderAfterSale:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody OrderAfterSale resources){
        return new ResponseEntity<>(orderAfterSaleService.create(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @Log("修改订单售后")
    @ApiOperation(value = "修改订单售后", hidden = true)
    @PreAuthorize("@el.check('orderAfterSale:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody OrderAfterSale resources){
        orderAfterSaleService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除订单售后")
    @ApiOperation(value = "删除订单售后", hidden = true)
    @PreAuthorize("@el.check('orderAfterSale:del')")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        orderAfterSaleService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}