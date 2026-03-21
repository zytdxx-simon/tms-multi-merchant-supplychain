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
package me.zhengjie.modules.merchant.domain;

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
@Table(name="merchant_info")
public class MerchantInfo implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "merchant_info_id")
    @ApiModelProperty(value = "商户序号")
    private Integer merchantInfoId;

    @Column(name = "merchant_info_code",unique = true)
    @ApiModelProperty(value = "商户编号")
    private String merchantInfoCode;

    @Column(name = "user_info_code",unique = true)
    @ApiModelProperty(value = "用户基表id", hidden = true)
    private String userInfoCode;

    @Column(name = "merchant_name")
    @ApiModelProperty(value = "商户姓名")
    private String merchantName;

    @Column(name = "merchant_phone")
    @ApiModelProperty(value = "联系方式")
    private String merchantPhone;

    @Column(name = "remark")
    @ApiModelProperty(value = "备注")
    private String remark;

    @Column(name = "create_time")
    @ApiModelProperty(value = "创建时间", hidden = true)
    private Date createTime;

    @Column(name = "update_time")
    @ApiModelProperty(value = "更新时间", hidden = true)
    private Date updateTime;

    @Column(name = "login_account")
    @ApiModelProperty(value = "登录账号", hidden = true)
    private String loginAccount;

    public void copy(MerchantInfo source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }
}