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
package me.zhengjie.modules.order.domain;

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
* @author Surjur
* @date 2022-03-08
**/
@Entity
@Data
@Table(name="tally_sheet_operation_log")
public class TallySheetOperationLog implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tally_sheet_operation_log_id")
    @ApiModelProperty(value = "理货单操作日志序号")
    private Integer tallySheetOperationLogId;

    @Column(name = "goods_info_type")
    @ApiModelProperty(value = "商品类型")
    private String goodsInfoType;

    @Column(name = "goods_info_code")
    @ApiModelProperty(value = "区域(活动)商品编号")
    private String goodsInfoCode;

    @Column(name = "operation_person_name")
    @ApiModelProperty(value = "操作人名字")
    private String operationPersonName;

    @Column(name = "operation_person_phone")
    @ApiModelProperty(value = "操作人联系号码")
    private String operationPersonPhone;

    @Column(name = "action")
    @ApiModelProperty(value = "动作")
    private String action;

    @Column(name = "operation_content")
    @ApiModelProperty(value = "操作内容")
    private String operationContent;

    @Column(name = "create_time")
    @ApiModelProperty(value = "操作时间")
    private Date createTime;

    @Column(name = "update_time")
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    @Column(name = "tally_sheet_code")
    @ApiModelProperty(value = "理货单编号")
    private String tallySheetCode;

    public void copy(TallySheetOperationLog source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }
}