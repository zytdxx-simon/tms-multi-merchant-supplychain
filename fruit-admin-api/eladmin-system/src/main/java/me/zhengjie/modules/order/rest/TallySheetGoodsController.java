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
package me.zhengjie.modules.order.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.Log;
import me.zhengjie.modules.order.domain.TallySheetGoods;
import me.zhengjie.modules.order.service.TallySheetGoodsService;
import me.zhengjie.modules.order.service.dto.TallySheetGoodsQueryCriteria;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
* @website https://el-admin.vip
* @author surjur
* @date 2021-12-10
**/
@RestController
@RequiredArgsConstructor
@ApiIgnore
@Api(tags = "理货单商品管理")
@RequestMapping("/api/tallySheetGoods")
public class TallySheetGoodsController {

    private final TallySheetGoodsService tallySheetGoodsService;

    @Log("导出数据")
    @ApiOperation("导出数据")
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('tallySheetGoods:list')")
    public void download(HttpServletResponse response, TallySheetGoodsQueryCriteria criteria) throws IOException {
        tallySheetGoodsService.download(tallySheetGoodsService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("查询理货单商品")
    @ApiOperation("查询理货单商品")
    @PreAuthorize("@el.check('tallySheetGoods:list')")
    public ResponseEntity<Object> query(TallySheetGoodsQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(tallySheetGoodsService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增理货单商品")
    @ApiOperation("新增理货单商品")
    @PreAuthorize("@el.check('tallySheetGoods:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody TallySheetGoods resources){
        return new ResponseEntity<>(tallySheetGoodsService.create(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @Log("修改理货单商品")
    @ApiOperation("修改理货单商品")
    @PreAuthorize("@el.check('tallySheetGoods:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody TallySheetGoods resources){
        tallySheetGoodsService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除理货单商品")
    @ApiOperation("删除理货单商品")
    @PreAuthorize("@el.check('tallySheetGoods:del')")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        tallySheetGoodsService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}