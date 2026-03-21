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
package me.zhengjie.modules.driver.domain;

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
* @date 2022-03-01
**/
@Entity
@Data
@Table(name="driver_info")
public class DriverInfo implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "driver_info_id")
    @ApiModelProperty(value = "司机序号 [编辑]")
    private Integer driverInfoId;

    @Column(name = "driver_info_code",unique = true)
    @ApiModelProperty(value = "司机编号 [编辑]")
    private String driverInfoCode;

    @Column(name = "login_account")
    @ApiModelProperty(value = "登录账号", hidden = true)
    private String loginAccount;

    @Column(name = "user_info_code",unique = true)
    @ApiModelProperty(value = "用户", hidden = true)
    private String userInfoCode;

    @Column(name = "driver_name")
    @ApiModelProperty(value = "司机姓名 [新增/编辑]")
    private String driverName;

    @Column(name = "driver_phone")
    @ApiModelProperty(value = "联系方式 [新增/编辑]")
    private String driverPhone;

    @Column(name = "remark")
    @ApiModelProperty(value = "备注 [新增/编辑]")
    private String remark;

    @Column(name = "create_time")
    @ApiModelProperty(value = "创建时间", hidden = true)
    private Date createTime;

    @Column(name = "update_time")
    @ApiModelProperty(value = "更新时间", hidden = true)
    private Date updateTime;

    public void copy(DriverInfo source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }
}