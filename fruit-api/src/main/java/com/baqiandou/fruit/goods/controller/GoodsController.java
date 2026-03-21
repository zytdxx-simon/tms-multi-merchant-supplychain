package com.baqiandou.fruit.goods.controller;

import com.baqiandou.fruit.common.util.JsonResult;
import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.goods.dto.ActivityGoodsInfoDetailDTO;
import com.baqiandou.fruit.goods.dto.AreaGoodsInfoDetailDTO;
import com.baqiandou.fruit.goods.dto.GoodsInfoListDTO;
import com.baqiandou.fruit.goods.dto.IndexActivityDTO;
import com.baqiandou.fruit.goods.param.ActivityGoodsDetailParam;
import com.baqiandou.fruit.goods.param.ActivityGoodsListParam;
import com.baqiandou.fruit.goods.param.GoodsDetailParam;
import com.baqiandou.fruit.goods.param.GoodsListParam;
import com.baqiandou.fruit.goods.service.GoodsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author surjur
 */
@RestController
@RequestMapping(value = "/goods")
@Validated
@Slf4j
public class GoodsController {

    @Resource
    private GoodsService goodsService;

    /**
     * 区域商品列表
     * @param goodsListParam
     * @return
     */
    @PostMapping("/list")
    public JsonResult list(@RequestHeader(value = "x-auth-token", required = false) String xAuthToken, @RequestBody @Valid GoodsListParam goodsListParam) {
        goodsListParam.setXAuthToken(xAuthToken);
        GnPage<GoodsInfoListDTO> list = goodsService.list(goodsListParam);

        return JsonResult.success(list);
    }

    /**
     * 活动商品列表
     */
    @PostMapping("/activityGoodsList")
    public JsonResult activityGoodsList(@RequestHeader(value = "x-auth-token", required = false) String xAuthToken, @RequestBody @Valid ActivityGoodsListParam activityGoodsListParam) {
        activityGoodsListParam.setXAuthToken(xAuthToken);
        IndexActivityDTO indexActivityDTO = goodsService.activityGoodsList(activityGoodsListParam);

        return JsonResult.success(indexActivityDTO);
    }

    /**
     * 区域商品详情
     * @param goodsDetailParam
     * @return
     */
    @PostMapping("/detail")
    public JsonResult detail(@RequestHeader(value = "x-auth-token", required = false) String xAuthToken, @RequestBody @Valid GoodsDetailParam goodsDetailParam) {
        goodsDetailParam.setXAuthToken(xAuthToken);
        AreaGoodsInfoDetailDTO detail = goodsService.detail(goodsDetailParam);

        return JsonResult.success(detail);
    }

    /**
     * 活动商品详情
     * @param activityGoodsDetailParam
     * @return
     */
    @PostMapping("/activityGoodsDetail")
    public JsonResult activityGoodsDetail(@RequestHeader(value = "x-auth-token", required = false) String xAuthToken, @RequestBody @Valid ActivityGoodsDetailParam activityGoodsDetailParam) {
        activityGoodsDetailParam.setXAuthToken(xAuthToken);
        ActivityGoodsInfoDetailDTO detail = goodsService.activityGoodsDetail(activityGoodsDetailParam);

        return JsonResult.success(detail);
    }
}
