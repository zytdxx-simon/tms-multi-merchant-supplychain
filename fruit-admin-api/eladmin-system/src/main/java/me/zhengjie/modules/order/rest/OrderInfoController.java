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
import me.zhengjie.db.dto.OrderInfoWithGoodsInfoDto;
import me.zhengjie.modules.order.domain.OrderInfo;
import me.zhengjie.modules.order.request.AccordRefundRequest;
import me.zhengjie.modules.order.service.OrderInfoService;
import me.zhengjie.modules.order.service.dto.OrderInfoQueryCriteria;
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
* @date 2021-12-09
**/
@RestController
@RequiredArgsConstructor
@Api(tags = "订单管理")
@RequestMapping("/api/orderInfo")
public class OrderInfoController {

    private final OrderInfoService orderInfoService;

    @Log("导出数据")
    @ApiOperation("导出数据")
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('orderInfo:list')")
    public void download(HttpServletResponse response, OrderInfoQueryCriteria criteria) throws IOException {
        orderInfoService.download(orderInfoService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("查询订单")
    @ApiOperation("查询订单")
    @ApiResponses({@ApiResponse(code = 200, message = "", response = OrderInfoWithGoodsInfoDto.class)})
    @PreAuthorize("@el.check('orderInfo:list')")
    public ResponseEntity<Object> query(OrderInfoQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(orderInfoService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @GetMapping("/detail")
    @Log("查询订单详情")
    @ApiOperation("订单详情")
    @ApiImplicitParam(name = "orderInfoId", value = "订单ID")
    @ApiResponses({@ApiResponse(code = 200, message = "", response = OrderInfoWithGoodsInfoDto.class)})
    @PreAuthorize("@el.check('orderInfo:detail')")
    public ResponseEntity<Object> detail(Integer orderInfoId){
        return new ResponseEntity<>(orderInfoService.findById(orderInfoId),HttpStatus.OK);
    }

    @GetMapping("/detailByCode")
    @Log("查询订单详情通过code")
    @ApiOperation("查询订单详情通过code")
    @ApiImplicitParam(name = "orderInfoCode", value = "订单CODE")
    @ApiResponses({@ApiResponse(code = 200, message = "", response = OrderInfoWithGoodsInfoDto.class)})
    @PreAuthorize("@el.check('orderInfo:detail')")
    public ResponseEntity<Object> detailByCode(String orderInfoCode){
        return new ResponseEntity<>(orderInfoService.findByCode(orderInfoCode),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增订单")
    @ApiOperation(value = "新增订单", hidden = true)
    @PreAuthorize("@el.check('orderInfo:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody OrderInfo resources){
        return new ResponseEntity<>(orderInfoService.create(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @Log("修改订单")
    @ApiOperation("订单备注")
    @PreAuthorize("@el.check('orderInfo:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody OrderInfo resources){
        orderInfoService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("accordRefund")
    @Log("售后退款")
    @ApiOperation("售后退款")
    @PreAuthorize("@el.check('orderInfo:accordRefund')")
    public ResponseEntity<Object> accordRefund(@Validated @RequestBody AccordRefundRequest accordRefundRequest) {
        orderInfoService.accordRefund(accordRefundRequest);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除订单")
    @ApiOperation(value = "删除订单", hidden = true)
    @PreAuthorize("@el.check('orderInfo:del')")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        orderInfoService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}