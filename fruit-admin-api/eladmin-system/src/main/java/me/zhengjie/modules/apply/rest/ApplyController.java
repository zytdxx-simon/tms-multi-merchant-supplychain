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
package me.zhengjie.modules.apply.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.Log;
import me.zhengjie.modules.apply.service.ApplyService;
import me.zhengjie.modules.apply.service.dto.ApplyModifyDto;
import me.zhengjie.modules.apply.service.dto.ApplyQueryCriteria;
import me.zhengjie.modules.merchant.domain.StoreInfo;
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
* @date 2021-12-07
**/
@RestController
@RequiredArgsConstructor
@Api(tags = "申请单管理")
@RequestMapping("/api/apply")
public class ApplyController {

    private final ApplyService applyService;

    @Log("导出数据")
    @ApiOperation(value = "导出数据", hidden = true)
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('apply:list')")
    public void download(HttpServletResponse response, ApplyQueryCriteria criteria) throws IOException {
        applyService.download(applyService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("申请单列表")
    @ApiOperation("申请单列表")
    @PreAuthorize("@el.check('apply:list')")
    public ResponseEntity<Object> query(ApplyQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(applyService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @GetMapping("/detail")
    @Log("申请单详情")
    @ApiOperation("申请单详情")
    @ApiImplicitParam(name = "storeInfoId", value = "门店ID：目前设计是一个门店一个申请单，所有门店和申请单是同一条记录")
    @PreAuthorize("@el.check('apply:detail')")
    public ResponseEntity<Object> detail(Integer storeInfoId){
        return new ResponseEntity<>(applyService.findById(storeInfoId),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增申请单管理")
    @ApiOperation(value = "新增申请单", hidden = true)
    @PreAuthorize("@el.check('apply:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody StoreInfo resources){
        return new ResponseEntity<>(applyService.create(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @Log("修改申请单")
    @ApiOperation("通过/驳回")
    @PreAuthorize("@el.check('apply:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody ApplyModifyDto resources){
        applyService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除申请单管理")
    @ApiOperation(value = "删除申请单", hidden = true)
    @PreAuthorize("@el.check('apply:del')")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        applyService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}