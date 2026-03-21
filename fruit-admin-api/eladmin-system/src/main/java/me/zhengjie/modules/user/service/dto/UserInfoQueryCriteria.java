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
package me.zhengjie.modules.user.service.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import me.zhengjie.annotation.Query;

/**
* @website https://el-admin.vip
* @author surjur
* @date 2021-12-08
**/
@Data
public class UserInfoQueryCriteria{

    /** 模糊 */
    @Query(type = Query.Type.INNER_LIKE)
    @ApiModelProperty(value = "用户编码")
    private String userInfoCode;

    /** 模糊 */
    @Query(type = Query.Type.INNER_LIKE)
    @ApiModelProperty(value = "登录账号")
    private String phone;

    /** 精确 */
    @Query
    @ApiModelProperty(value = "账号状态 1正常 2冻结")
    private Integer status;

    /** 精确 */
    @Query
    @ApiModelProperty(value = "账号类型 c端用户member 商户merchant 司机driver business业务员")
    private String type;
}