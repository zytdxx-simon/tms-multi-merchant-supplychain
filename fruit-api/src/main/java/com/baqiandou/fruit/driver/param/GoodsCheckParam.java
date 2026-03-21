package com.baqiandou.fruit.driver.param;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class GoodsCheckParam {

    /**
     * 送货单号
     */
    private String tallySheetCode;

    /**
     * 送货单商品编号
     */
    private String goodsCode;

    /**
     * 送货单商品类型
     */
    private String goodsType;

    /**
     * 实际总重量/总数量，最终值
     */
    private BigDecimal actualTotalWeight;

    /**
     * 商品数量，最终值
     */
    private Integer goodsNum;
}
