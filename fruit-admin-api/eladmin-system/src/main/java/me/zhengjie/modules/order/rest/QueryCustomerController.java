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
import me.zhengjie.modules.merchant.service.StoreInfoService;
import me.zhengjie.modules.merchant.service.dto.StoreInfoQueryCriteria;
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
* @author zhangyt
* @date 2023-1-28
**/
@RestController
@RequiredArgsConstructor
@Api(tags = "客户查询")
@RequestMapping("/api/queryCustomer")
public class QueryCustomerController {

    private final OrderInfoService orderInfoService;

    private final StoreInfoService storeInfoService;

    @Log("导出数据")
    @ApiOperation("导出数据")
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('orderInfo:list')")
    public void download(HttpServletResponse response, OrderInfoQueryCriteria criteria) throws IOException {
        orderInfoService.download(orderInfoService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("查询客户")
    @ApiOperation("查询客户")
    @PreAuthorize("@el.check('storeInfo:list')")
    public ResponseEntity<Object> query(Integer days,String createTime , Pageable pageable){
        return new ResponseEntity<>(storeInfoService.queryCustomer(days,createTime,pageable),HttpStatus.OK);
    }
}