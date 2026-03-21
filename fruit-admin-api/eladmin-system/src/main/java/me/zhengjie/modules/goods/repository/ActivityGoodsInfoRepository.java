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
package me.zhengjie.modules.goods.repository;

import me.zhengjie.modules.goods.domain.ActivityGoodsInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
* @website https://el-admin.vip
* @author surjur
* @date 2021-12-09
**/
public interface ActivityGoodsInfoRepository extends JpaRepository<ActivityGoodsInfo, Integer>, JpaSpecificationExecutor<ActivityGoodsInfo> {
    /**
    * 根据 ActivityGoodsInfoCode 查询
    * @param activity_goods_info_code /
    * @return /
    */
    ActivityGoodsInfo findByActivityGoodsInfoCode(String activity_goods_info_code);
}