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
package me.zhengjie.modules.merchant.service;

import me.zhengjie.modules.merchant.domain.StoreInfo;
import me.zhengjie.modules.merchant.service.dto.StoreInfoDto;
import me.zhengjie.modules.merchant.service.dto.StoreInfoQueryCriteria;
import org.springframework.data.domain.Pageable;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
* @website https://el-admin.vip
* @description 服务接口
* @author surjur
* @date 2021-12-08
**/
public interface StoreInfoService {

    Map<String,Object> queryCustomer(Integer days,String createTime, Pageable pageable);

    /**
    * 查询数据分页
    * @param criteria 条件
    * @param pageable 分页参数
    * @return Map<String,Object>
    */
    Map<String,Object> queryAll(StoreInfoQueryCriteria criteria, Pageable pageable);

    /**
    * 查询所有数据不分页
    * @param criteria 条件参数
    * @return List<StoreInfoDto>
    */
    List<StoreInfoDto> queryAll(StoreInfoQueryCriteria criteria);

    /**
     * 根据ID查询
     * @param storeInfoId ID
     * @return StoreInfoDto
     */
    StoreInfoDto findById(Integer storeInfoId);

    /**
    * 创建
    * @param resources /
    * @return StoreInfoDto
    */
    StoreInfoDto create(StoreInfo resources);

    /**
    * 编辑
    * @param resources /
    */
    void update(StoreInfo resources);

    /**
    * 多选删除
    * @param ids /
    */
    void deleteAll(Integer[] ids);

    /**
    * 导出数据
    * @param all 待导出的数据
    * @param response /
    * @throws IOException /
    */
    void download(List<StoreInfoDto> all, HttpServletResponse response) throws IOException;
}