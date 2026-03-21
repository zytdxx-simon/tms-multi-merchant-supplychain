package com.baqiandou.fruit.order.param;

import com.baqiandou.fruit.common.param.BaseParam;
import com.baqiandou.fruit.goods.dto.ShoppingCartGoodsDTO;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class OrderCreateParam extends BaseParam {

    /**
     * 当前门店编码
     */
    @NotEmpty(message = "门店编码不能为空")
    private String storeInfoCode;

    /**
     * 购物车商品列表
     * goodsType
     * goodsCode
     * goodsCount
     */
    List<ShoppingCartGoodsDTO> shoppingCartGoodsList;

    /**
     * 备注
     */
    private String remark;
}
