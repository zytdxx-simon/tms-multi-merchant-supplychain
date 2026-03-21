package com.baqiandou.fruit.driver.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;

/**
 * @author surjur
 */

@Data
@Accessors(chain = true)
public class SingleGoodsDetailParam extends BaseParam {

    /**
     * 收货单号
     */
    @NotEmpty(message = "收货单号不能为空")
    private String tallySheetCode;

    /**
     * 区域(活动)商品编号(ID) <br/>
     * 二维码的内容
     * 按件打印二维码内容：组编号(area/activity)@商品编码@好果帮商品@日期(2022-02-16) <br/>
     * 过电子秤打印二维码内容：组编号(1/2)商品ID(最多8位)@好果帮商品@重量(公斤单位)@日期(20201205)@唯一码 <br/>
     */
    @NotEmpty(message = "商品编码不能为空")
    private String goodsCode;

    /**
     * 商品类型 area/activity
     */
    private String goodsType;
}
