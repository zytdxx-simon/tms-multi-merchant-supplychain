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
package me.zhengjie.modules.driver.repository;

import me.zhengjie.modules.driver.domain.DriverInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
* @website https://el-admin.vip
* @author surjur
* @date 2022-03-01
**/
public interface DriverInfoRepository extends JpaRepository<DriverInfo, Integer>, JpaSpecificationExecutor<DriverInfo> {
    /**
    * 根据 DriverInfoCode 查询
    * @param driver_info_code /
    * @return /
    */
    DriverInfo findByDriverInfoCode(String driver_info_code);
    /**
    * 根据 UserInfoCode 查询
    * @param user_info_code /
    * @return /
    */
    DriverInfo findByUserInfoCode(String user_info_code);
}