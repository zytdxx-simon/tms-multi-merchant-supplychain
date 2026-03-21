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
package me.zhengjie.modules.marketing.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.Log;
import me.zhengjie.modules.marketing.domain.Banner;
import me.zhengjie.modules.marketing.service.BannerService;
import me.zhengjie.modules.marketing.service.dto.BannerQueryCriteria;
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
* @date 2022-03-23
**/
@RestController
@RequiredArgsConstructor
@Api(tags = "banner管理")
@RequestMapping("/api/banner")
public class BannerController {

    private final BannerService bannerService;

    @Log("导出数据")
    @ApiOperation(value = "导出数据", hidden = true)
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('banner:list')")
    public void download(HttpServletResponse response, BannerQueryCriteria criteria) throws IOException {
        bannerService.download(bannerService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("查询banner")
    @ApiOperation("查询banner")
    @PreAuthorize("@el.check('banner:list')")
    public ResponseEntity<Object> query(BannerQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(bannerService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @GetMapping("/detail")
    @Log("查询banner详情")
    @ApiOperation("查询banner详情")
    @ApiImplicitParam(name = "bannerId", value = "值为banner_id")
    @PreAuthorize("@el.check('banner:detail')")
    public ResponseEntity<Object> detail(Integer bannerId){
        return new ResponseEntity<>(bannerService.findById(bannerId),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增banner")
    @ApiOperation("新增banner")
    @PreAuthorize("@el.check('banner:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody Banner resources){
        return new ResponseEntity<>(bannerService.create(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @Log("修改banner")
    @ApiOperation("修改banner")
    @PreAuthorize("@el.check('banner:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody Banner resources){
        bannerService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除banner")
    @ApiOperation("删除banner")
    @PreAuthorize("@el.check('banner:del')")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        bannerService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}