package com.baqiandou.fruit.store.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class ApplySubmitParam extends BaseParam {

    /**
     * 申请编号
     */
    private String applyCode;

    /**
     * 店铺名称
     */
    private String storeName;

    /**
     * 省
     */
    private String province;

    private String provinceCode;

    /**
     * 市
     */
    private String city;

    /**
     * 市code
     */
    private String cityCode;

    /**
     * 区
     */
    private String region;

    private String regionCode;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 店铺联系手机号
     */
    private String contactPhone;

    /**
     * 店铺联系人
     */
    private String contactName;

    /**
     * 店铺门头图
     */
    private String shopImage;

    /**
     * 经度
     */
    private BigDecimal lon;

    /**
     * 纬度
     */
    private BigDecimal lat;

    /**
     * 备注
     */
    private String remark;

}
