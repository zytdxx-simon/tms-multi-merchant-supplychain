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
import me.zhengjie.modules.goods.domain.AreaGoodsInfo;
import me.zhengjie.modules.goods.service.AreaGoodsInfoService;
import me.zhengjie.modules.goods.service.dto.AreaGoodsInfoQueryCriteria;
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
@Api(tags = "区域[站点]商品管理")
@RequestMapping("/api/areaGoodsInfo")
public class AreaGoodsInfoController {

    private final AreaGoodsInfoService areaGoodsInfoService;

    @Log("导出数据")
    @ApiOperation(value = "导出数据", hidden = true)
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('areaGoodsInfo:list')")
    public void download(HttpServletResponse response, AreaGoodsInfoQueryCriteria criteria) throws IOException {
        areaGoodsInfoService.download(areaGoodsInfoService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("查询区域商品")
    @ApiOperation("区域商品列表")
    @PreAuthorize("@el.check('areaGoodsInfo:list')")
    public ResponseEntity<Object> query(AreaGoodsInfoQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(areaGoodsInfoService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @GetMapping("/detailWithGoodsInfo")
    @Log("查询活动商品详情[理货单查询]")
    @ApiOperation("区域商品详情[理货单查询]")
    @ApiImplicitParam(name = "goodsInfoCode", value = "区域商品编码")
    @PreAuthorize("@el.check('areaGoodsInfo:detail')")
    public ResponseEntity<Object> detailWithGoodsInfo(String goodsInfoCode){
        return new ResponseEntity<>(areaGoodsInfoService.detailWithGoodsInfo(goodsInfoCode),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增区域商品")
    @ApiOperation("新增区域商品")
    @PreAuthorize("@el.check('areaGoodsInfo:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody AreaGoodsInfo resources){
        return new ResponseEntity<>(areaGoodsInfoService.create(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @Log("修改区域商品")
    @ApiOperation("修改区域商品")
    @PreAuthorize("@el.check('areaGoodsInfo:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody AreaGoodsInfo resources){
        areaGoodsInfoService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除区域商品")
    @ApiOperation(value = "删除区域商品", hidden = true)
    @PreAuthorize("@el.check('areaGoodsInfo:del')")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        areaGoodsInfoService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}