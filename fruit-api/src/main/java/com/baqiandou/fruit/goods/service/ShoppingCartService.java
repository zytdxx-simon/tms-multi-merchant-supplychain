package com.baqiandou.fruit.goods.service;

import com.baqiandou.fruit.common.db.entity.FreightTemplateEntity;
import com.baqiandou.fruit.goods.dto.FreightAndRealPayAmountDTO;
import com.baqiandou.fruit.goods.dto.ShoppingCartDetailDTO;
import com.baqiandou.fruit.goods.param.*;

import java.util.List;

/**
 * @author surjur
 */
public interface ShoppingCartService {

    /**
     * 增加商品
     * @param addGoodsParam
     */
    void addGoods(AddGoodsParam addGoodsParam);

    /**
     * 删除商品
     * @param delGoodsParam
     */
    void delGoods(DelGoodsParam delGoodsParam);

    /**
     * 商品变动
     * @param goodsCountChangeParam
     */
    void goodsCountChange(GoodsCountChangeParam goodsCountChangeParam);

    /**
     * 刷新购物车
     * @param refreshParam
     */
    ShoppingCartDetailDTO refresh(RefreshParam refreshParam);

    /**
     * 运费模板
     * @return
     */
    List<FreightTemplateEntity> freightTemplate();

    /**
     * 运费和订单总金额
     * @param freightAndRealPayAmountParam
     * @return
     */
    FreightAndRealPayAmountDTO freightAndRealPayAmount(FreightAndRealPayAmountParam freightAndRealPayAmountParam);
}
