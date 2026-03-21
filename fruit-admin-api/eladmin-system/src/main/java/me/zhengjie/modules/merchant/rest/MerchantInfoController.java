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
package me.zhengjie.modules.merchant.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.Log;
import me.zhengjie.modules.merchant.domain.MerchantInfo;
import me.zhengjie.modules.merchant.service.MerchantInfoService;
import me.zhengjie.modules.merchant.service.dto.MerchantInfoQueryCriteria;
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
* @date 2021-12-08
**/
@RestController
@RequiredArgsConstructor
@Api(tags = "在籍商户管理")
@RequestMapping("/api/merchantInfo")
public class MerchantInfoController {

    private final MerchantInfoService merchantInfoService;

    @Log("导出数据")
    @ApiOperation("导出数据")
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('merchantInfo:list')")
    public void download(HttpServletResponse response, MerchantInfoQueryCriteria criteria) throws IOException {
        merchantInfoService.download(merchantInfoService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("在籍商户")
    @ApiOperation("在籍商户")
    @PreAuthorize("@el.check('merchantInfo:list')")
    public ResponseEntity<Object> query(MerchantInfoQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(merchantInfoService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @GetMapping("/detail")
    @Log("商户详情")
    @ApiOperation("详情")
    @PreAuthorize("@el.check('merchantInfo:detail')")
    @ApiImplicitParam(name = "merchantInfoId", value = "商户ID")
    public ResponseEntity<Object> detail(Integer merchantInfoId){
        return new ResponseEntity<>(merchantInfoService.findById(merchantInfoId),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增在籍商户")
    @ApiOperation(value = "新增在籍商户", hidden = true)
    @PreAuthorize("@el.check('merchantInfo:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody MerchantInfo resources){
        return new ResponseEntity<>(merchantInfoService.create(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @Log("修改在籍商户")
    @ApiOperation("编辑")
    @PreAuthorize("@el.check('merchantInfo:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody MerchantInfo resources){
        merchantInfoService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除在籍商户")
    @ApiOperation(value = "删除在籍商户", hidden = true)
    @PreAuthorize("@el.check('merchantInfo:del')")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        merchantInfoService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}