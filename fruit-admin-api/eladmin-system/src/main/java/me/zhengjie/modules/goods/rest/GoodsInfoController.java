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

import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.Log;
import me.zhengjie.modules.goods.service.GoodsInfoService;
import me.zhengjie.modules.goods.service.dto.GoodsInfoCreateDto;
import me.zhengjie.modules.goods.service.dto.GoodsInfoDto;
import me.zhengjie.modules.goods.service.dto.GoodsInfoQueryCriteria;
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
@Api(tags = "商品管理")
@RequestMapping("/api/goodsInfo")
public class GoodsInfoController {

    private final GoodsInfoService goodsInfoService;

    @Log("导出数据")
    @ApiOperation(value = "导出数据", hidden = true)
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('goodsInfo:list')")
    public void download(HttpServletResponse response, GoodsInfoQueryCriteria criteria) throws IOException {
        goodsInfoService.download(goodsInfoService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("查询商品")
    @ApiOperation("商品列表")
    @PreAuthorize("@el.check('goodsInfo:list')")
    public ResponseEntity<Object> query(GoodsInfoQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(goodsInfoService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @GetMapping("/detail")
    @Log("查询商品详情")
    @ApiOperation("商品详情")
    @ApiResponses({@ApiResponse(code = 200, message = "", response = GoodsInfoDto.class)})
    @ApiImplicitParam(name = "goodsInfoId", value = "商品ID")
    @PreAuthorize("@el.check('goodsInfo:detail')")
    public ResponseEntity<Object> query(Integer goodsInfoId){
        return new ResponseEntity<>(goodsInfoService.findById(goodsInfoId),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增商品")
    @ApiOperation("新增商品")
    @PreAuthorize("@el.check('goodsInfo:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody GoodsInfoCreateDto resources){
        return new ResponseEntity<>(goodsInfoService.create(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @Log("修改商品")
    @ApiOperation("编辑/上下架/改分类")
    @PreAuthorize("@el.check('goodsInfo:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody GoodsInfoCreateDto goods){
        goodsInfoService.update(goods);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除商品")
    @ApiOperation("删除商品")
    @PreAuthorize("@el.check('goodsInfo:del')")
    @ApiImplicitParam(name = "ids", value = "商品ID数组")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        goodsInfoService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}