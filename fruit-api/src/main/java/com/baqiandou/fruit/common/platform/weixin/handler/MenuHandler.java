package com.baqiandou.fruit.common.platform.weixin.handler;

import com.baqiandou.fruit.common.platform.weixin.builder.ImageBuilder;
import com.baqiandou.fruit.common.platform.weixin.constant.WxMpConstant;
import me.chanjar.weixin.common.session.WxSessionManager;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import org.springframework.stereotype.Component;

import java.util.Map;

import static me.chanjar.weixin.common.api.WxConsts.EventType;

/**
 * @author Binary Wang(https://github.com/binarywang)
 */
@Component
public class MenuHandler extends AbstractHandler {

    @Override
    public WxMpXmlOutMessage handle(WxMpXmlMessage wxMessage,
                                    Map<String, Object> context, WxMpService weixinService,
                                    WxSessionManager sessionManager) {
        switch (wxMessage.getEvent()) {
            case EventType.VIEW:
                return null;
            case EventType.CLICK:
                if (WxMpConstant.EVENT_KEY_KEFU.equals(wxMessage.getEventKey())) {
                    return new ImageBuilder().build(WxMpConstant.MEDIA_ID_KEFU, wxMessage, weixinService);
                }
            default:
                return null;
        }


    }

}
