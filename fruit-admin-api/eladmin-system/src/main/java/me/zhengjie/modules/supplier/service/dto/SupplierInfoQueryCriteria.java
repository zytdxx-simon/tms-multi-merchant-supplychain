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
package me.zhengjie.modules.supplier.service.dto;

import lombok.Data;
import java.util.List;
import me.zhengjie.annotation.Query;

/**
* @website https://el-admin.vip
* @author zhangyt
* @date 2022-12-16
**/
@Data
public class SupplierInfoQueryCriteria{

    /** 精确 */
    @Query
    private String supplierCode;

    /** 模糊 */
    @Query(type = Query.Type.INNER_LIKE)
    private String supplierName;

    /** 模糊 */
    @Query(type = Query.Type.INNER_LIKE)
    private String supplierAddress;

    /** 精确 */
    @Query
    private String supplierLinkman;

    /** 模糊 */
    @Query(type = Query.Type.INNER_LIKE)
    private String supplierLinkmobile;

    /** 精确 */
    @Query
    private String supplierType;

    /** 模糊 */
    @Query(type = Query.Type.INNER_LIKE)
    private String supplierFullname;
}