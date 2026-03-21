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
package me.zhengjie.modules.driver.service;

import me.zhengjie.modules.driver.domain.DriverInfo;
import me.zhengjie.modules.driver.service.dto.DriverInfoDto;
import me.zhengjie.modules.driver.service.dto.DriverInfoQueryCriteria;
import org.springframework.data.domain.Pageable;
import java.util.Map;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

/**
* @website https://el-admin.vip
* @description 服务接口
* @author surjur
* @date 2022-03-01
**/
public interface DriverInfoService {

    /**
    * 查询数据分页
    * @param criteria 条件
    * @param pageable 分页参数
    * @return Map<String,Object>
    */
    Map<String,Object> queryAll(DriverInfoQueryCriteria criteria, Pageable pageable);

    /**
    * 查询所有数据不分页
    * @param criteria 条件参数
    * @return List<DriverInfoDto>
    */
    List<DriverInfoDto> queryAll(DriverInfoQueryCriteria criteria);

    /**
     * 根据ID查询
     * @param driverInfoId ID
     * @return DriverInfoDto
     */
    DriverInfoDto findById(Integer driverInfoId);

    /**
    * 创建
    * @param resources /
    * @return DriverInfoDto
    */
    DriverInfoDto create(DriverInfo resources);

    /**
    * 编辑
    * @param resources /
    */
    void update(DriverInfo resources);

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
    void download(List<DriverInfoDto> all, HttpServletResponse response) throws IOException;
}