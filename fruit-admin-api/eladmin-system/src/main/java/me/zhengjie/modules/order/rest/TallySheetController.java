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
package me.zhengjie.modules.order.rest;

import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.Log;
import me.zhengjie.db.dto.GoodsSearchDto;
import me.zhengjie.db.dto.TallySheetWithGoodsInfoDto;
import me.zhengjie.db.entity.TallySheetEntity;
import me.zhengjie.modules.order.domain.TallySheet;
import me.zhengjie.modules.order.request.*;
import me.zhengjie.modules.order.service.TallySheetService;
import me.zhengjie.modules.order.service.dto.TallySheetQueryCriteria;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
* @website https://el-admin.vip
* @author surjur
* @date 2021-12-10
**/
@RestController
@RequiredArgsConstructor
@Api(tags = "理货单管理")
@RequestMapping("/api/tallySheet")
public class TallySheetController {

    private final TallySheetService tallySheetService;

    @Log("导出数据")
    @ApiOperation("导出数据")
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('tallySheet:list')")
    public void download(HttpServletResponse response, TallySheetQueryCriteria criteria) throws IOException {
        tallySheetService.download(tallySheetService.queryAll(criteria), response);
    }

    @Log("单个理货单导出数据")
    @ApiOperation("单个理货单导出数据")
    @ApiImplicitParam(name = "tallSheetId", value = "理货单ID")
    @GetMapping(value = "/singleDownload")
    @PreAuthorize("@el.check('tallySheet:list')")
    public void singleDownload(HttpServletResponse response, Integer tallSheetId) {
        tallySheetService.singleDownload(response, tallSheetId);
    }

    @Log("理货单包导出")
    @ApiOperation("理货单包导出")
    @ApiImplicitParam(name = "exportTime", value = "导出日期 格式为 2022-12-12")
    @GetMapping(value = "/tallySheetPackageDownload")
    @PreAuthorize("@el.check('tallySheet:list')")
    public void tallySheetPackageDownload(HttpServletRequest request, HttpServletResponse response, String exportTime) {
        tallySheetService.tallySheetPackageDownload(request, response, exportTime);
    }

    @Log("采购单导出")
    @ApiOperation("采购单导出")
    @ApiImplicitParam(name = "exportTime", value = "导出日期 格式为 2022-12-12")
    @GetMapping(value = "/purchaseOrderDownload")
    @PreAuthorize("@el.check('orderInfo:list')")
    public void purchaseOrderDownload(HttpServletResponse response, String exportTime) {
        tallySheetService.purchaseOrderDownload(response, exportTime);
    }

    @Log("结算单导出")
    @ApiOperation("结算单导出")
    @ApiImplicitParam(name = "exportTime", value = "导出日期 格式为 2022-12-12")
    @GetMapping(value = "/jiSuanPurchaseOrder")
    @PreAuthorize("@el.check('orderInfo:list')")
    public void jiSuanPurchaseOrder(HttpServletResponse response, String exportTime) {
        tallySheetService.jiSuanPurchaseOrder(response, exportTime);
    }

    @Log("装车单导出")
    @ApiOperation("装车单导出")
    @ApiImplicitParam(name = "exportTime", value = "导出日期 格式为 2022-12-12")
    @GetMapping(value = "/exportZhuangcheOrder")
    @PreAuthorize("@el.check('orderInfo:list')")
    public void exportZhuangcheOrder(HttpServletResponse response, String exportTime, String deliverMemo) {
        tallySheetService.exportZhuangcheOrder(response, exportTime,deliverMemo);
    }

    @Log("供应商清单导出")
    @ApiOperation("供应商清单导出")
    @ApiImplicitParam(name = "exportTime", value = "导出日期 格式为 2022-12-12")
    @GetMapping(value = "/exportSupplierSheet")
    @PreAuthorize("@el.check('orderInfo:list')")
    public void exportSupplierSheet(HttpServletResponse response, String[] exportTime, String supplierCodeInfo) {
        tallySheetService.exportSupplierSheet(response, exportTime,supplierCodeInfo);
    }

    @Log("门店采购清单导出")
    @ApiOperation("门店采购清单导出")
    @ApiImplicitParam(name = "exportTime", value = "导出日期 格式为 2022-12-12")
    @GetMapping(value = "/exportShopSheet")
    @PreAuthorize("@el.check('orderInfo:list')")
    public void exportShopSheet(HttpServletResponse response, String[] exportTime, String storeInfoCode,String deliverMemo) {
        tallySheetService.exportShopSheet(response, exportTime,storeInfoCode,deliverMemo);
    }

    @PutMapping("/printLabel")
    @Log("按件商品打印不干胶")
    @ApiOperation("按件商品打印不干胶")
    @PreAuthorize("@el.check('tallySheet:list')")
    public ResponseEntity<Object> printLabel(@Validated @RequestBody PrintLabelRequest printLabelRequest){
        tallySheetService.printLabel(printLabelRequest);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping
    @Log("查询理货单")
    @ApiOperation("理货单列表")
    @ApiResponses({@ApiResponse(code = 200, message = "", response = TallySheetEntity.class)})
    @PreAuthorize("@el.check('tallySheet:list')")
    public ResponseEntity<Object> query(TallySheetQueryCriteria criteria, Pageable pageable){
       /* //从新排序
        List< Sort.Order> orders=new ArrayList< Sort.Order>();
        Sort.Order order1 = new Sort.Order(Sort.Direction.DESC, "createDate");//自定义属性，订单生成日期
        Sort.Order order2 = new Sort.Order(Sort.Direction.DESC, "deliverMemo");
        orders.add(order1);
        orders.add(order2);
        int pageNum = pageable.getPageNumber();
        int pageSize = pageable.getPageSize();
        Pageable pageableN= PageRequest.of(pageNum, pageSize, Sort.by(orders));*/

        return new ResponseEntity<>(tallySheetService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @GetMapping("/detail")
    @Log("查询理货单详情")
    @ApiOperation("理货单详情")
    @ApiImplicitParam(name = "tallySheetId", value = "理货单ID")
    @ApiResponses({@ApiResponse(code = 200, message = "", response = TallySheetWithGoodsInfoDto.class)})
    @PreAuthorize("@el.check('tallySheet:detail')")
    public ResponseEntity<Object> detail(Integer tallySheetId){
        return new ResponseEntity<>(tallySheetService.findById(tallySheetId),HttpStatus.OK);
    }

    @GetMapping("/detailByCode")
    @Log("通过编码查询理货单详情")
    @ApiOperation("通过编码查询理货单详情")
    @ApiImplicitParam(name = "tallySheetCode", value = "理货单CODE")
    @ApiResponses({@ApiResponse(code = 200, message = "", response = TallySheetWithGoodsInfoDto.class)})
    @PreAuthorize("@el.check('tallySheet:detail')")
    public ResponseEntity<Object> detailByCode(String tallySheetCode){
        return new ResponseEntity<>(tallySheetService.findByCode(tallySheetCode),HttpStatus.OK);
    }

    @PutMapping
    @Log("分配司机/完结订单/备注")
    @ApiOperation("分配司机/完结订单/备注")
    @PreAuthorize("@el.check('tallySheet:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody TallySheet resources){
        tallySheetService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PostMapping("/goodsAdd")
    @Log("审查理货单[新增理货单商品]")
    @ApiOperation("审查理货单[新增理货单商品]")
    @PreAuthorize("@el.check('tallySheet:GoodsAdd')")
    public ResponseEntity<Object> goodsAdd(@Validated @RequestBody CorrectTallySheetRequest resources){
        return new ResponseEntity<>(tallySheetService.correctTallySheetWithCreate(resources), HttpStatus.OK);
    }

    @GetMapping("/goodsSearch")
    @Log("审查理货单[新增理货单商品]商品搜索")
    @ApiOperation("审查理货单[新增理货单商品]商品搜索")
    @ApiResponses({@ApiResponse(code = 200, message = "", response = GoodsSearchDto.class)})
    @PreAuthorize("@el.check('tallySheet:list')")
    public ResponseEntity<Object> goodsSearch(GoodsSearchRequest goodsSearchRequest){
        return new ResponseEntity<>(tallySheetService.goodsSearch(goodsSearchRequest),HttpStatus.OK);
    }

    @PutMapping("/goodsEdit")
    @Log("审查理货单[修改理货单商品]")
    @ApiOperation("审查理货单[修改理货单商品]")
    @PreAuthorize("@el.check('tallySheet:GoodsEdit')")
    public ResponseEntity<Object> goodsEdit(@Validated @RequestBody CorrectTallySheetRequest resources){
        return new ResponseEntity<>(tallySheetService.correctTallySheet(resources), HttpStatus.OK);
    }

    @PutMapping("/reviewSubmit")
    @Log("提交审查完的理货单")
    @ApiOperation("提交审查完的理货单")
    @ApiImplicitParam(name = "tallySheetCode", value = "理货单编码，只要传一个字符串，不用参数名")
    @PreAuthorize("@el.check('tallySheet:submit')")
    public ResponseEntity<Object> reviewSubmit(@RequestBody String tallySheetCode){
        tallySheetService.reviewSubmit(tallySheetCode);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/goodsCheck")
    @Log("校核理货单[修改理货单商品]")
    @ApiOperation("校核理货单[修改理货单商品]")
    @PreAuthorize("@el.check('tallySheet:GoodsEdit')")
    public ResponseEntity<Object> checkGoods(@Validated @RequestBody GoodsCheckRequest goodsCheckRequest){
        return new ResponseEntity<>(tallySheetService.goodsCheck(goodsCheckRequest), HttpStatus.OK);
    }

    @PutMapping("/submit")
    @Log("提交校核完的理货单")
    @ApiOperation("提交校核完的理货单")
    @PreAuthorize("@el.check('tallySheet:submit')")
    public ResponseEntity<Object> submit(@Validated @RequestBody TallySheetSubmitRequest resources){
        tallySheetService.submit(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/reorder")
    @Log("返单[把理货单从待送达变成待校核]")
    @ApiOperation("返单[把理货单从待送达变成待校核]")
    @ApiImplicitParam(name = "tallySheetCode", value = "理货单编码，只要传一个字符串，不用参数名")
    @PreAuthorize("@el.check('tallySheet:submit')")
    public ResponseEntity<Object> reorder(@RequestBody String tallySheetCode){
        tallySheetService.reorder(tallySheetCode);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/close")
    @Log("关闭理货单")
    @ApiOperation("关闭理货单")
    @ApiImplicitParam(name = "tallySheetCode", value = "理货单编码，只要传一个字符串，不用参数名")
    @PreAuthorize("@el.check('tallySheet:edit')")
    public ResponseEntity<Object> close(@RequestBody String tallySheetCode){
        tallySheetService.close(tallySheetCode);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/refundFreight")
    @Log("退运费")
    @ApiOperation("退运费")
    @ApiImplicitParam(name = "tallySheetId", value = "理货单ID, 只要传一个ID，不用参数名")
    @PreAuthorize("@el.check('tallySheet:refundFreight')")
    public ResponseEntity<Object> refundFreight(@RequestBody Integer tallySheetId){
        tallySheetService.refundFreight(tallySheetId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除理货单")
    @ApiOperation(value = "删除理货单", hidden = true)
    @PreAuthorize("@el.check('tallySheet:del')")
    @DeleteMapping
    public ResponseEntity<Object> delete(@RequestBody Integer[] ids) {
        tallySheetService.deleteAll(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}