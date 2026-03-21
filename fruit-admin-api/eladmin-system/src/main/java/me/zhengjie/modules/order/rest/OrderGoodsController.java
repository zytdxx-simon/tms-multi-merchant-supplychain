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

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.Log;
import me.zhengjie.modules.order.domain.OrderGoods;
import me.zhengjie.modules.order.service.OrderGoodsService;
import me.zhengjie.modules.order.service.dto.OrderGoodsQueryCriteria;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
* @website https://el-admin.vip
* @author surjur
* @date 2021-12-09
**/
@RestController
@RequiredArgsConstructor
@ApiIgnore
@Api(tags = "订单商品管理")
@RequestMapping("/api/orderGoods")
public class OrderGoodsController {

    private final OrderGoodsService orderGoodsService;

    @Log("导出数据")
    @ApiOperation("导出数据")
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('orderGoods:list')")
    public void download(HttpServletResponse response, OrderGoodsQueryCriteria criteria) throws IOException {
        orderGoodsService.download(orderGoodsService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("查询订单商品")
    @ApiOperation("查询订单商品")
    @PreAuthorize("@el.check('orderGoods:list')")
    public ResponseEntity<Object> query(OrderGoodsQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(orderGoodsService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增订单商品")
    @ApiOperation("新增订单商品")
    @PreAuthorize("@el.check('orderGoods:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody OrderGoods resources){
        return new ResponseEntity<>(orderGoodsService.create(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @Log("修改订单商品")
    @ApiOperation("修改订单商品")
    @PreAuthorize("@el.check('orderGoods:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody OrderGoods resources){
        orderGoodsService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除订单商品")
    @ApiOperation("删除订单商品")
    @PreAuthorize("@el.check('orderGoods:del')")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        orderGoodsService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}