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

import me.zhengjie.modules.goods.domain.AreaGoodsInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
* @website https://el-admin.vip
* @author surjur
* @date 2021-12-09
**/
public interface AreaGoodsInfoRepository extends JpaRepository<AreaGoodsInfo, Integer>, JpaSpecificationExecutor<AreaGoodsInfo> {
    /**
    * 根据 AreaGoodsInfoCode 查询
    * @param area_goods_info_code /
    * @return /
    */
    AreaGoodsInfo findByAreaGoodsInfoCode(String area_goods_info_code);
    /**
    * 根据 GoodsInfoCode 查询
    * @param goods_info_code /
    * @return /
    */
    AreaGoodsInfo findByGoodsInfoCode(String goods_info_code);
}