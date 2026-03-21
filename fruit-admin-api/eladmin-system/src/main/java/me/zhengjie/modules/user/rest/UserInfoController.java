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
package me.zhengjie.modules.user.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.Log;
import me.zhengjie.modules.user.domain.UserInfo;
import me.zhengjie.modules.user.service.UserInfoService;
import me.zhengjie.modules.user.service.dto.UserInfoQueryCriteria;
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
* @date 2021-12-08
**/
@RestController
@RequiredArgsConstructor
@Api(tags = "用户管理")
@RequestMapping("/api/userInfo")
public class UserInfoController {

    private final UserInfoService userInfoService;

    @Log("导出数据")
    @ApiOperation(value = "导出数据")
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('userInfo:list')")
    public void download(HttpServletResponse response, UserInfoQueryCriteria criteria) throws IOException {
        userInfoService.download(userInfoService.queryAll(criteria), response);
    }

    @GetMapping
    @Log("注册用户")
    @ApiOperation("注册用户")
    @PreAuthorize("@el.check('userInfo:list')")
    public ResponseEntity<Object> query(UserInfoQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(userInfoService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增用户")
    @ApiOperation(value = "新增用户", hidden = true)
    @PreAuthorize("@el.check('userInfo:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody UserInfo resources){
        return new ResponseEntity<>(userInfoService.create(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @Log("修改用户")
    @ApiOperation("停用/启用")
    @PreAuthorize("@el.check('userInfo:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody UserInfo resources){
        userInfoService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除用户")
    @ApiOperation(value = "删除用户", hidden = true)
    @PreAuthorize("@el.check('userInfo:del')")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        userInfoService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}