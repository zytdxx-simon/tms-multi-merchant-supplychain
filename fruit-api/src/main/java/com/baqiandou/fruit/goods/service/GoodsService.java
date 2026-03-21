package com.baqiandou.fruit.goods.service;

import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.goods.dto.ActivityGoodsInfoDetailDTO;
import com.baqiandou.fruit.goods.dto.AreaGoodsInfoDetailDTO;
import com.baqiandou.fruit.goods.dto.GoodsInfoListDTO;
import com.baqiandou.fruit.goods.dto.IndexActivityDTO;
import com.baqiandou.fruit.goods.param.ActivityGoodsDetailParam;
import com.baqiandou.fruit.goods.param.ActivityGoodsListParam;
import com.baqiandou.fruit.goods.param.GoodsDetailParam;
import com.baqiandou.fruit.goods.param.GoodsListParam;

/**
 * @author surjur
 */
public interface GoodsService {

    /**
     * 商品列表
     * @return
     */
    GnPage<GoodsInfoListDTO> list(GoodsListParam goodsListParam);

    /**
     * 首页活动商品列表
     * @param activityGoodsListParam
     * @return
     */
    IndexActivityDTO activityGoodsList(ActivityGoodsListParam activityGoodsListParam);

    /**
     * 商品详情
     * @param goodsDetailParam
     * @return
     */
    AreaGoodsInfoDetailDTO detail(GoodsDetailParam goodsDetailParam);

    /**
     * 活动商品详情
     * @param activityGoodsDetailParam
     * @return
     */
    ActivityGoodsInfoDetailDTO activityGoodsDetail(ActivityGoodsDetailParam activityGoodsDetailParam);
}
