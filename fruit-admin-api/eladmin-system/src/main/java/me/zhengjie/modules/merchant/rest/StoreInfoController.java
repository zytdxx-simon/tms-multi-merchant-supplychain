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
import me.zhengjie.modules.merchant.domain.StoreInfo;
import me.zhengjie.modules.merchant.service.StoreInfoService;
import me.zhengjie.modules.merchant.service.dto.StoreInfoQueryCriteria;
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
@Api(tags = "门店管理")
@RequestMapping("/api/storeInfo")
public class StoreInfoController {

    private final StoreInfoService storeInfoService;

    @Log("导出数据")
    @ApiOperation("导出数据")
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('storeInfo:list')")
    public void download(HttpServletResponse response, StoreInfoQueryCriteria criteria) throws IOException {
        storeInfoService.download(storeInfoService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("门店管理")
    @ApiOperation("门店管理")
    @PreAuthorize("@el.check('storeInfo:list')")
    public ResponseEntity<Object> query(StoreInfoQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(storeInfoService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @GetMapping("/detail")
    @Log("门店详情")
    @ApiOperation("详情")
    @ApiImplicitParam(name = "storeInfoId", value = "门店ID")
    @PreAuthorize("@el.check('storeInfo:detail')")
    public ResponseEntity<Object> query(Integer storeInfoId){
        return new ResponseEntity<>(storeInfoService.findById(storeInfoId),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增门店管理")
    @ApiOperation(value = "新增门店管理", hidden = true)
    @PreAuthorize("@el.check('storeInfo:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody StoreInfo resources){
        return new ResponseEntity<>(storeInfoService.create(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @Log("修改门店管理")
    @ApiOperation("修改")
    @PreAuthorize("@el.check('storeInfo:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody StoreInfo resources){
        storeInfoService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除门店管理")
    @ApiOperation(value = "删除门店管理", hidden = true)
    @PreAuthorize("@el.check('storeInfo:del')")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        storeInfoService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}