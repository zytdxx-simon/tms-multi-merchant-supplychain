package com.baqiandou.fruit.goods.controller;

import com.baqiandou.fruit.common.db.entity.FreightTemplateEntity;
import com.baqiandou.fruit.common.util.JsonResult;
import com.baqiandou.fruit.goods.dto.FreightAndRealPayAmountDTO;
import com.baqiandou.fruit.goods.dto.ShoppingCartDetailDTO;
import com.baqiandou.fruit.goods.param.*;
import com.baqiandou.fruit.goods.service.ShoppingCartService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author surjur
 */
@RestController
@RequestMapping(value = "/shoppingCart")
@Validated
@Slf4j
public class ShoppingCartController {

    @Resource
    private ShoppingCartService shoppingCartService;

    /**
     * 增加商品
     * @return
     */
    @PostMapping("/addGoods")
    public JsonResult addGoods(@RequestBody @Valid AddGoodsParam addGoodsParam) {
        shoppingCartService.addGoods(addGoodsParam);

        return JsonResult.success();
    }

    @PostMapping("/goodsCountChange")
    public JsonResult goodsCountChange(@RequestBody @Valid GoodsCountChangeParam goodsCountChangeParam) {
        shoppingCartService.goodsCountChange(goodsCountChangeParam);

        return JsonResult.success();
    }

    /**
     * 删除商品
     * @return
     */
    @PostMapping("/delGoods")
    public JsonResult delGoods(@RequestBody @Valid DelGoodsParam delGoodsParam) {
        shoppingCartService.delGoods(delGoodsParam);

        return JsonResult.success();
    }

    /**
     * 刷新购物车
     * @return
     */
    @PostMapping("/refresh")
    public JsonResult refresh(@RequestBody @Valid RefreshParam refreshParam) {
        ShoppingCartDetailDTO refresh = shoppingCartService.refresh(refreshParam);

        return JsonResult.success(refresh);
    }

    /**
     * 运费模板
     * @return
     */
    @PostMapping("/freightTemplate")
    public JsonResult freightTemplate() {
        List<FreightTemplateEntity> freightTemplateEntities = shoppingCartService.freightTemplate();

        return JsonResult.success(freightTemplateEntities);
    }

    /**
     * 运费和订单总金额
     * @param freightAndRealPayAmountParam
     * @return
     */
    @PostMapping("/freightAndRealPayAmount")
    public JsonResult freightAndRealPayAmount(@RequestBody @Valid FreightAndRealPayAmountParam freightAndRealPayAmountParam) {
        FreightAndRealPayAmountDTO freightAndRealPayAmountDTO = shoppingCartService.freightAndRealPayAmount(freightAndRealPayAmountParam);

        return JsonResult.success(freightAndRealPayAmountDTO);
    }
}
