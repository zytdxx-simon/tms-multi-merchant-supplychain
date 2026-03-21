package com.baqiandou.fruit.common.platform;

import com.baqiandou.fruit.common.enumm.PayTypeEnum;
import com.baqiandou.fruit.common.platform.weixin.impl.WeixinPay;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author surjur
 */
@Component
public class PayFactory {

    @Autowired
    private WeixinPay weixinPay;

    public Pay getPayClient(PayTypeEnum payTypeEnum) {
        switch (payTypeEnum) {
            case WECHAT:
                return weixinPay;
            default:
                break;
        }

        return null;
    }
}
