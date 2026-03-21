package com.baqiandou.fruit.goods.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class GoodsListParam extends BaseParam {

    /**
     * 是否是首页列表
     */
    private Integer isIndex;

    /**
     * 分类id
     */
    private Integer categoryId;

    /**
     * 是否是购物车商品(顺便带点)
     */
    private Integer isShoppingCart;

    /**
     * 城市码
     */
    private String cityCode;

    /**
     * 排序规则
     * 1 综合
     * 2 销量降序
     * 3 价格升序
     * 4 价格降序
     */
    private Integer sortType;

    /**
     * 商品名称关键字
     */
    private String keywords;

    /**
     * 不用前端传
     */
    private String xAuthToken;
}
