package com.baqiandou.fruit.driver.controller;

import com.baqiandou.fruit.common.util.IpUtil;
import com.baqiandou.fruit.common.util.JsonResult;
import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.driver.dto.DeliveryNoteCollectDTO;
import com.baqiandou.fruit.driver.dto.DeliveryNoteDetailDTO;
import com.baqiandou.fruit.driver.dto.DeliveryNoteListDTO;
import com.baqiandou.fruit.driver.param.*;
import com.baqiandou.fruit.driver.service.DeliveryNoteService;
import com.baqiandou.fruit.order.dto.TallySheetGoodsDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 送货单控制器
 * @author surjur
 */
@RestController
@RequestMapping(value = "/deliverNote")
@Validated
@Slf4j
public class DeliveryNoteController {

    @Resource
    private DeliveryNoteService deliveryNoteService;

    /**
     * 送货单列表
     * @param deliveryNoteListParam
     * @return
     */
    @PostMapping("/list")
    public JsonResult list(@RequestBody @Valid DeliveryNoteListParam deliveryNoteListParam) {
        GnPage<DeliveryNoteListDTO> list = deliveryNoteService.list(deliveryNoteListParam);

        return JsonResult.success(list);
    }

    /**
     * 批量开始配送
     * @param
     * @return
     */
    @PostMapping("/batchDelivery")
    public JsonResult batchDelivery(@RequestBody @Valid BatchDeliveryParam batchDeliveryParam) {
        deliveryNoteService.batchDelivery(batchDeliveryParam);

        return JsonResult.success();
    }

    /**
     * 采集收货单
     * @param
     * @return
     */
    @PostMapping("/collect")
    public JsonResult collect(@RequestBody @Valid CollectTallySheetParam collectTallySheetParam) {
        DeliveryNoteCollectDTO collect = deliveryNoteService.collect(collectTallySheetParam);

        return JsonResult.success(collect);
    }

    /**
     * 收货单详情
     * @param
     * @return
     */
    @PostMapping("/detail")
    public JsonResult detail(@RequestBody @Valid DeliverNoteDetailParam deliverNoteDetailParam) {
        DeliveryNoteDetailDTO detail = deliveryNoteService.detail(deliverNoteDetailParam);

        return JsonResult.success(detail);
    }

    /**
     * 收货单单个商品详情
     * @param
     * @return
     */
    @PostMapping("/singleGoodsDetail")
    public JsonResult singleGoodsDetail(@RequestBody @Valid SingleGoodsDetailParam singleGoodsDetailParam) {
        TallySheetGoodsDTO detail = deliveryNoteService.singleGoodsDetail(singleGoodsDetailParam);

        return JsonResult.success(detail);
    }


    /**
     * 商品扫码校核
     * @param
     * @return
     */
    @PostMapping("/goodsScanCheck")
    public JsonResult goodsScanCheck(@RequestBody @Valid GoodsCheckParam goodsCheckParam) {
        deliveryNoteService.goodsScanCheck(goodsCheckParam);

        return JsonResult.success();
    }

    /**
     * 商品校核
     * @param
     * @return
     */
    @PostMapping("/goodsCheck")
    public JsonResult goodsCheck(@RequestBody @Valid GoodsCheckParam goodsCheckParam) {
        deliveryNoteService.goodsCheck(goodsCheckParam);

        return JsonResult.success();
    }

    /**
     * 校核提交
     * @param
     * @return
     */
    @PostMapping("/submit")
    public JsonResult submit(@RequestBody @Valid SubmitParam submitParam) {
        deliveryNoteService.submit(submitParam);

        return JsonResult.success();
    }

    /**
     * 出示付款码
     */
    @PostMapping("/showPaymentCode")
    public JsonResult showPaymentCode(@RequestBody @Valid ShowPaymentCodeParam showPaymentCodeParam, HttpServletRequest request) {
        showPaymentCodeParam.setClientIp(IpUtil.getIpAddr(request));
        String url = deliveryNoteService.showPaymentCode(showPaymentCodeParam);
        Map<String, String> map = new LinkedHashMap<>();
        map.put("codeUrl", url);

        return JsonResult.success(map);
    }

    /**
     * 出示付款码
     */
    @PostMapping("/remark")
    public JsonResult remark(@RequestBody @Valid RemarkParam remarkParam) {
        deliveryNoteService.remark(remarkParam);

        return JsonResult.success();
    }
}
