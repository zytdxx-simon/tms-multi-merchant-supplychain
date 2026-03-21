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
package me.zhengjie.modules.goods.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.Log;
import me.zhengjie.modules.goods.domain.Category;
import me.zhengjie.modules.goods.service.CategoryService;
import me.zhengjie.modules.goods.service.dto.CategoryQueryCriteria;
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
@Api(tags = "商品分类管理")
@RequestMapping("/api/category")
public class CategoryController {

    private final CategoryService categoryService;

    @Log("导出数据")
    @ApiOperation(value = "导出数据", hidden = true)
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('category:list')")
    public void download(HttpServletResponse response, CategoryQueryCriteria criteria) throws IOException {
        categoryService.download(categoryService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("查询分类")
    @ApiOperation("分类列表")
    @PreAuthorize("@el.check('category:list')")
    public ResponseEntity<Object> query(CategoryQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(categoryService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @GetMapping("/indexList")
    @Log("无分页首页分类")
    @ApiOperation("无分页首页分类")
    @PreAuthorize("@el.check('category:list')")
    public ResponseEntity<Object> indexList(){
        return new ResponseEntity<>(categoryService.indexList(),HttpStatus.OK);
    }

    @GetMapping("/normalList")
    @Log("无分页普通分类")
    @ApiOperation("无分页普通分类")
    @PreAuthorize("@el.check('category:list')")
    public ResponseEntity<Object> normalList(){
        return new ResponseEntity<>(categoryService.normalList(),HttpStatus.OK);
    }

    @GetMapping("/detail")
    @Log("查询分类详情")
    @ApiOperation("分类详情")
    @ApiImplicitParam(name = "categoryId", value = "分类ID")
    @PreAuthorize("@el.check('category:detail')")
    public ResponseEntity<Object> detail(Integer categoryId){
        return new ResponseEntity<>(categoryService.findById(categoryId),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增分类")
    @ApiOperation("新增分类")
    @PreAuthorize("@el.check('category:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody Category resources){
        return new ResponseEntity<>(categoryService.create(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @Log("修改分类")
    @ApiOperation("修改分类")
    @PreAuthorize("@el.check('category:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody Category resources){
        categoryService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除分类")
    @ApiOperation("删除分类")
    @ApiImplicitParam(name = "ids", value = "分类ID数组")
    @PreAuthorize("@el.check('category:del')")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        categoryService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}