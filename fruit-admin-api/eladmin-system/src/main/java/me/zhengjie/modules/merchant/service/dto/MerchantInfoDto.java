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
package me.zhengjie.modules.merchant.service.dto;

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
public class MerchantInfoDto implements Serializable {

    /** 用户id */
    private Integer merchantInfoId;

    /** 商户编号 */
    private String merchantInfoCode;

    /** 用户基表id */
    private String userInfoCode;

    /** 姓名 */
    private String merchantName;

    /** 联系电话 */
    private String merchantPhone;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 登录账号 */
    private String loginAccount;

    private Integer storeCount;
}