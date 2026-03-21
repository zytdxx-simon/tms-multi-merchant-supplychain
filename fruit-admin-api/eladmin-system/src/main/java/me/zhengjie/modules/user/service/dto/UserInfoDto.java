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

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
* @website https://el-admin.vip
* @description /
* @author surjur
* @date 2021-12-08
**/
@Data
public class UserInfoDto implements Serializable {

    /** 用户id */
    private Integer userInfoId;

    /** 用户编码 */
    private String userInfoCode;

    /** 用户名 */
    private String username;

    /** 昵称 */
    private String nickname;

    /** 真名 */
    private String realname;

    /** 头像 */
    private String avatar;

    /** 0未知 1男性 2女性 默认0 */
    private Integer sex;

    /** 密码hash值 */
    private String passwordHash;

    /** 邮箱 */
    private String email;

    /** 登录账号 */
    private String phone;

    /** 上级ID */
    private Integer parentId;

    /** 账号状态 */
    private Integer status;

    /** 账号类型 */
    private String type;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 登录salt */
    private String loginSalt;
}