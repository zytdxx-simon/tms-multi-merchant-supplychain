package com.baqiandou.fruit.store.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * B2B门店助手授权提交参数
 * 接收微信小程序 bb-plugin getRetailInfo 返回的授权信息
 *
 * @author generated
 */
@Data
@Accessors(chain = true)
public class B2bAuthParam extends BaseParam {

    /**
     * 门店名称（插件 retailName）
     */
    private String storeName;

    /**
     * 联系电话（插件 phone）
     */
    private String contactPhone;

    /**
     * 经营者姓名（插件 managerName）
     */
    private String contactName;

    /**
     * 门店地址（插件 storeAddress，完整地址字符串）
     */
    private String address;

    /**
     * 门店类型（插件 storeType）
     */
    private String storeType;

    /**
     * 企业名称（插件 businessName）
     */
    private String businessName;

    /**
     * 营业执照注册号（插件 businessId）
     */
    private String businessId;

    /**
     * 门店助手 openid（插件 openid，用于消息触达）
     */
    private String b2bOpenid;

}
