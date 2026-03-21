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
package me.zhengjie.modules.order.service;

import me.zhengjie.db.dto.GoodsSearchDto;
import me.zhengjie.db.dto.TallySheetWithGoodsInfoDto;
import me.zhengjie.db.entity.TallySheetEntity;
import me.zhengjie.modules.order.domain.TallySheet;
import me.zhengjie.modules.order.request.*;
import me.zhengjie.modules.order.service.dto.TallySheetDto;
import me.zhengjie.modules.order.service.dto.TallySheetQueryCriteria;
import org.springframework.data.domain.Pageable;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
* @website https://el-admin.vip
* @description 服务接口
* @author surjur
* @date 2021-12-10
**/
public interface TallySheetService {

    /**
    * 查询数据分页
    * @param criteria 条件
    * @param pageable 分页参数
    * @return Map<String,Object>
    */
    Map<String,Object> queryAll(TallySheetQueryCriteria criteria, Pageable pageable);

    /**
    * 查询所有数据不分页
    * @param criteria 条件参数
    * @return List<TallySheetDto>
    */
    List<TallySheetEntity> queryAll(TallySheetQueryCriteria criteria);

    /**
     * 根据ID查询
     * @param tallySheetId ID
     * @return TallySheetDto
     */
    TallySheetWithGoodsInfoDto findById(Integer tallySheetId);

    /**
     * 根据CODE查询
     * @param tallySheetCode ID
     * @return TallySheetDto
     */
    TallySheetWithGoodsInfoDto findByCode(String tallySheetCode);

    /**
     * 待校验理货单导出数据
     * @param response
     * @param tallSheetId
     */
    void singleDownload(HttpServletResponse response, Integer tallSheetId);

    /**
     * 理货单包导出
     * @param exportTime
     */
    void tallySheetPackageDownload(HttpServletRequest request, HttpServletResponse response, String exportTime);

    /**
     * 采购单导出
     * @param response
     * @param exportTime
     */
    void purchaseOrderDownload(HttpServletResponse response, String exportTime);

    /**
     * 采购单导出
     * @param response
     * @param exportTime
     */
    void jiSuanPurchaseOrder(HttpServletResponse response, String exportTime);

    void exportZhuangcheOrder(HttpServletResponse response, String exportTime, String deliverMemo);

    void exportSupplierSheet(HttpServletResponse response, String[] exportTime, String supplierCodeInfo);


    void exportShopSheet(HttpServletResponse response, String[] exportTime, String storeInfoCode, String deliverMemo);

    /**
     * 打印不干胶
     */
    void printLabel(PrintLabelRequest printLabelRequest);

    /**
    * 创建
    * @param resources /
    * @return TallySheetDto
    */
    TallySheetDto create(TallySheet resources);

    /**
    * 编辑
    * @param resources /
    */
    void update(TallySheet resources);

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
    void download(List<TallySheetEntity> all, HttpServletResponse response) throws IOException;

    /**
     * 审查理货单[新增理货单商品]
     * <br/>在新增理货单商品时用到
     * @param correctTallySheetRequest
     */
    Integer correctTallySheetWithCreate(CorrectTallySheetRequest correctTallySheetRequest);

    /**
     * 商品搜素
     * @param goodsSearchRequest
     * @return
     */
    List<GoodsSearchDto> goodsSearch(GoodsSearchRequest goodsSearchRequest);

    /**
     * 审查理货单[修改理货单商品]
     * <br/>在订单退商品的时用到
     * <br/>在修改理货单商品时用到
     * @param correctTallySheetRequest
     */
    Integer correctTallySheet(CorrectTallySheetRequest correctTallySheetRequest);

    /**
     * 提交审查完的理货单
     * @param tallySheetCode
     */
    void reviewSubmit(String tallySheetCode);

    /**
     * 校核理货单[修改理货单商品]
     * @param goodsCheckRequest
     */
    Integer goodsCheck(GoodsCheckRequest goodsCheckRequest);

    /**
     * 提交校核完的理货单
     * @param tallySheetSubmitRequest
     */
    void submit(TallySheetSubmitRequest tallySheetSubmitRequest);

    /**
     * 返单[把理货单从待送达变成待校核]
     * @param tallySheetCode
     */
    void reorder(String tallySheetCode);

    /**
     * 关闭理货单
     * @param tallySheetCode
     */
    void close(String tallySheetCode);

    /**
     *
     * @param tallySheetId
     */
    void refundFreight(Integer tallySheetId);
}