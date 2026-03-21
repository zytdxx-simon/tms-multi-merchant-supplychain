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
import me.zhengjie.modules.goods.service.ActivityGoodsInfoService;
import me.zhengjie.modules.goods.service.dto.ActivityGoodsInfoCreateDto;
import me.zhengjie.modules.goods.service.dto.ActivityGoodsInfoQueryCriteria;
import me.zhengjie.modules.goods.service.dto.ActivityGoodsInfoUpdateDto;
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
@Api(tags = "营销管理")
@RequestMapping("/api/activityGoodsInfo")
public class ActivityGoodsInfoController {

    private final ActivityGoodsInfoService activityGoodsInfoService;

    @Log("导出数据")
    @ApiOperation(value = "导出数据", hidden = true)
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('activityGoodsInfo:list')")
    public void download(HttpServletResponse response, ActivityGoodsInfoQueryCriteria criteria) throws IOException {
        activityGoodsInfoService.download(activityGoodsInfoService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("查询活动商品")
    @ApiOperation("秒杀商品列表")
    @PreAuthorize("@el.check('activityGoodsInfo:list')")
    public ResponseEntity<Object> query(ActivityGoodsInfoQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(activityGoodsInfoService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @GetMapping("/detailWithGoodsInfo")
    @Log("查询活动商品详情[理货单查询]")
    @ApiOperation("秒杀商品详情[理货单查询]")
    @ApiImplicitParam(name = "goodsInfoCode", value = "秒杀商品编码")
    @PreAuthorize("@el.check('activityGoodsInfo:detail')")
    public ResponseEntity<Object> detailWithGoodsInfo(String goodsInfoCode){
        return new ResponseEntity<>(activityGoodsInfoService.detailWithGoodsInfo(goodsInfoCode),HttpStatus.OK);
    }

    @GetMapping("/detail")
    @Log("查询活动商品详情")
    @ApiOperation("秒杀商品详情")
    @ApiImplicitParam(name = "activityGoodsInfoId", value = "秒杀商品ID")
    @PreAuthorize("@el.check('activityGoodsInfo:detail')")
    public ResponseEntity<Object> detail(Integer activityGoodsInfoId){
        return new ResponseEntity<>(activityGoodsInfoService.findById(activityGoodsInfoId),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增活动商品")
    @ApiOperation("新增秒杀商品")
    @PreAuthorize("@el.check('activityGoodsInfo:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody ActivityGoodsInfoCreateDto resources){
        return new ResponseEntity<>(activityGoodsInfoService.create(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @Log("修改活动商品")
    @ApiOperation("编辑/暂停/开始")
    @PreAuthorize("@el.check('activityGoodsInfo:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody ActivityGoodsInfoUpdateDto resources){
        activityGoodsInfoService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除活动商品")
    @ApiOperation("删除活动商品")
    @ApiImplicitParam(name = "ids", value = "秒杀商品ID数组")
    @PreAuthorize("@el.check('activityGoodsInfo:del')")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        activityGoodsInfoService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}