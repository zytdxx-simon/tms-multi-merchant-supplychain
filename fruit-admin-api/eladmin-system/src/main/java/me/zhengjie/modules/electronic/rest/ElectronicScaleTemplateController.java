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
package me.zhengjie.modules.electronic.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.Log;
import me.zhengjie.modules.electronic.domain.ElectronicScaleTemplate;
import me.zhengjie.modules.electronic.service.ElectronicScaleTemplateService;
import me.zhengjie.modules.electronic.service.dto.ElectronicScaleTemplateQueryCriteria;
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
* @author Surjur
* @date 2022-03-07
**/
@RestController
@RequiredArgsConstructor
@Api(tags = "电子秤模板管理")
@RequestMapping("/api/electronicScaleTemplate")
public class ElectronicScaleTemplateController {

    private final ElectronicScaleTemplateService electronicScaleTemplateService;

    @Log("导出数据")
    @ApiOperation("导出数据")
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('electronicScaleTemplate:list')")
    public void download(HttpServletResponse response, ElectronicScaleTemplateQueryCriteria criteria) throws IOException {
        electronicScaleTemplateService.download(electronicScaleTemplateService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("查询电子秤模板列表")
    @ApiOperation("查询电子秤模板列表")
    @PreAuthorize("@el.check('electronicScaleTemplate:list')")
    public ResponseEntity<Object> query(ElectronicScaleTemplateQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(electronicScaleTemplateService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @GetMapping("/detail")
    @Log("查询电子秤模板详情")
    @ApiOperation("查询电子秤模板详情")
    @ApiImplicitParam(name = "electronicScaleTemplateId", value = "电子秤模板ID")
    @PreAuthorize("@el.check('electronicScaleTemplate:detail')")
    public ResponseEntity<Object> detail(Integer electronicScaleTemplateId){
        return new ResponseEntity<>(electronicScaleTemplateService.findById(electronicScaleTemplateId),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增电子秤模板")
    @ApiOperation("新增电子秤模板")
    @PreAuthorize("@el.check('electronicScaleTemplate:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody ElectronicScaleTemplate resources){
        return new ResponseEntity<>(electronicScaleTemplateService.create(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @Log("修改电子秤模板")
    @ApiOperation("修改电子秤模板")
    @PreAuthorize("@el.check('electronicScaleTemplate:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody ElectronicScaleTemplate resources){
        electronicScaleTemplateService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除电子秤模板")
    @ApiOperation("删除电子秤模板")
    @PreAuthorize("@el.check('electronicScaleTemplate:del')")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        electronicScaleTemplateService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}