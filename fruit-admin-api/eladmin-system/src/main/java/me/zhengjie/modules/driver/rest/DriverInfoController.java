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
package me.zhengjie.modules.driver.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.Log;
import me.zhengjie.modules.driver.domain.DriverInfo;
import me.zhengjie.modules.driver.service.DriverInfoService;
import me.zhengjie.modules.driver.service.dto.DriverInfoQueryCriteria;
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
* @date 2022-03-01
**/
@RestController
@RequiredArgsConstructor
@Api(tags = "司机管理")
@RequestMapping("/api/driverInfo")
public class DriverInfoController {

    private final DriverInfoService driverInfoService;

    @Log("导出数据")
    @ApiOperation(value = "导出数据", hidden = true)
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('driverInfo:list')")
    public void download(HttpServletResponse response, DriverInfoQueryCriteria criteria) throws IOException {
        driverInfoService.download(driverInfoService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("查询司机")
    @ApiOperation("查询司机")
    @PreAuthorize("@el.check('driverInfo:list')")
    public ResponseEntity<Object> query(DriverInfoQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(driverInfoService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @GetMapping("/detail")
    @Log("查询司机详情")
    @ApiOperation("查询司机详情")
    @ApiImplicitParam(name = "driverInfoId", value = "司机ID")
    @PreAuthorize("@el.check('driverInfo:detail')")
    public ResponseEntity<Object> detail(Integer driverInfoId){
        return new ResponseEntity<>(driverInfoService.findById(driverInfoId),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增司机")
    @ApiOperation("新增司机")
    @PreAuthorize("@el.check('driverInfo:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody DriverInfo resources){
        return new ResponseEntity<>(driverInfoService.create(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @Log("修改司机")
    @ApiOperation("修改司机")
    @PreAuthorize("@el.check('driverInfo:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody DriverInfo resources){
        driverInfoService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除司机")
    @ApiOperation(value = "删除司机", hidden = true)
    @PreAuthorize("@el.check('driverInfo:del')")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        driverInfoService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}