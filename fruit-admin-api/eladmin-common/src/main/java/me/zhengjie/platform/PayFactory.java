package me.zhengjie.platform;

import me.zhengjie.platform.weixin.impl.WeixinPay;
import me.zhengjie.utils.enums.PayTypeEnum;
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
