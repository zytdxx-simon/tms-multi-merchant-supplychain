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
package me.zhengjie.modules.user.domain;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
* @website https://el-admin.vip
* @description /
* @author surjur
* @date 2021-12-08
**/
@Entity
@Data
@Table(name="user_info")
public class UserInfo implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_info_id")
    @ApiModelProperty(value = "用户id")
    private Integer userInfoId;

    @Column(name = "user_info_code",unique = true)
    @ApiModelProperty(value = "用户编码")
    private String userInfoCode;

    @Column(name = "username")
    @ApiModelProperty(value = "用户名", hidden = true)
    private String username;

    @Column(name = "nickname")
    @ApiModelProperty(value = "昵称", hidden = true)
    private String nickname;

    @Column(name = "realname")
    @ApiModelProperty(value = "真名", hidden = true)
    private String realname;

    @Column(name = "avatar")
    @ApiModelProperty(value = "头像", hidden = true)
    private String avatar;

    @Column(name = "sex")
    @ApiModelProperty(value = "0未知 1男性 2女性 默认0", hidden = true)
    private Integer sex;

    @Column(name = "password_hash")
    @ApiModelProperty(value = "密码hash值", hidden = true)
    private String passwordHash;

    @Column(name = "email")
    @ApiModelProperty(value = "邮箱", hidden = true)
    private String email;

    @Column(name = "phone")
    @ApiModelProperty(value = "登录账号", hidden = true)
    private String phone;

    @Column(name = "parent_id")
    @ApiModelProperty(value = "上级ID", hidden = true)
    private Integer parentId;

    @Column(name = "status")
    @ApiModelProperty(value = "账号状态 1正常 2冻结")
    private Integer status;

    @Column(name = "type")
    @ApiModelProperty(value = "账号类型", hidden = true)
    private String type;

    @Column(name = "create_time")
    @ApiModelProperty(value = "创建时间", hidden = true)
    private Date createTime;

    @Column(name = "update_time")
    @ApiModelProperty(value = "更新时间", hidden = true)
    private Date updateTime;

    @Column(name = "login_salt")
    @ApiModelProperty(value = "登录salt", hidden = true)
    private String loginSalt;

    public void copy(UserInfo source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }
}