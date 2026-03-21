package com.baqiandou.fruit.common.platform.weixin.handler;

import com.baqiandou.fruit.common.platform.weixin.builder.ImageBuilder;
import com.baqiandou.fruit.common.platform.weixin.builder.TextBuilder;
import com.baqiandou.fruit.common.platform.weixin.constant.WxMpConstant;
import me.chanjar.weixin.common.session.WxSessionManager;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

import static me.chanjar.weixin.common.api.WxConsts.XmlMsgType;

/**
 * @author Binary Wang(https://github.com/binarywang)
 */
@Component
public class MsgHandler extends AbstractHandler {

    @Override
    public WxMpXmlOutMessage handle(WxMpXmlMessage wxMessage,
                                    Map<String, Object> context, WxMpService weixinService,
                                    WxSessionManager sessionManager) {

        if (!wxMessage.getMsgType().equals(XmlMsgType.EVENT)) {
            //TODO 暂时不用管 可以选择将消息保存到本地
        }

        //当用户输入关键词如“你好”，“客服”等，并且有客服在线时，把消息转发给在线客服
//        try {
//            if (StringUtils.startsWithAny(wxMessage.getContent(), "客服")
//                && weixinService.getKefuService().kfOnlineList()
//                .getKfOnlineList().size() > 0) {
//                return WxMpXmlOutMessage.TRANSFER_CUSTOMER_SERVICE()
//                    .fromUser(wxMessage.getToUser())
//                    .toUser(wxMessage.getFromUser()).build();
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
        if (StringUtils.startsWithAny(wxMessage.getContent(), "客服")) {
            return new ImageBuilder().build(WxMpConstant.MEDIA_ID_KEFU, wxMessage, weixinService);
        }

        String content = "感谢您的反馈，怪怪会及时处理的😊，也可输入【客服】，获取客服联系方式~";

        return new TextBuilder().build(content, wxMessage, weixinService);

    }

}
