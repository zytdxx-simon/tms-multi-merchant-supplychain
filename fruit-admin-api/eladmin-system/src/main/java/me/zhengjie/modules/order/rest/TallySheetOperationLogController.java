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
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.Log;
import me.zhengjie.modules.order.domain.TallySheetOperationLog;
import me.zhengjie.modules.order.service.TallySheetOperationLogService;
import me.zhengjie.modules.order.service.dto.TallySheetOperationLogDto;
import me.zhengjie.modules.order.service.dto.TallySheetOperationLogQueryCriteria;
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
* @date 2022-03-08
**/
@RestController
@RequiredArgsConstructor
@Api(tags = "理货单操作日志管理")
@RequestMapping("/api/tallySheetOperationLog")
public class TallySheetOperationLogController {

    private final TallySheetOperationLogService tallySheetOperationLogService;

    @Log("导出数据")
    @ApiOperation(value = "导出数据", hidden = true)
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('tallySheetOperationLog:list')")
    public void download(HttpServletResponse response, TallySheetOperationLogQueryCriteria criteria) throws IOException {
        tallySheetOperationLogService.download(tallySheetOperationLogService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("查询理货单操作日志")
    @ApiOperation("查询理货单操作日志")
    @ApiResponses({@ApiResponse(code = 200, message = "", response = TallySheetOperationLogDto.class)})
    @PreAuthorize("@el.check('tallySheetOperationLog:list')")
    public ResponseEntity<Object> query(TallySheetOperationLogQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(tallySheetOperationLogService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增理货单操作日志")
    @ApiOperation(value = "新增理货单操作日志", hidden = true)
    @PreAuthorize("@el.check('tallySheetOperationLog:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody TallySheetOperationLog resources){
        return new ResponseEntity<>(tallySheetOperationLogService.create(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @Log("修改理货单操作日志")
    @ApiOperation(value = "修改理货单操作日志", hidden = true)
    @PreAuthorize("@el.check('tallySheetOperationLog:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody TallySheetOperationLog resources){
        tallySheetOperationLogService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除理货单操作日志")
    @ApiOperation(value = "删除理货单操作日志", hidden = true)
    @PreAuthorize("@el.check('tallySheetOperationLog:del')")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        tallySheetOperationLogService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}