package com.baqiandou.fruit.common.platform.weixin.handler;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baqiandou.fruit.common.cache.UserRedisCache;
import com.baqiandou.fruit.common.db.dao.UserThirdAccountInfoDao;
import com.baqiandou.fruit.common.db.entity.UserThirdAccountInfoEntity;
import com.baqiandou.fruit.common.enumm.Channel;
import com.baqiandou.fruit.common.platform.weixin.builder.TextBuilder;
import com.baqiandou.fruit.user.dto.UserDTO;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.session.WxSessionManager;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import me.chanjar.weixin.mp.bean.result.WxMpUser;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Map;

/**
 * @author Binary Wang(https://github.com/binarywang)
 */
@Slf4j
@Component
public class SubscribeHandler extends AbstractHandler {

    @Resource
    private UserRedisCache userRedisCache;

    @Resource
    private UserThirdAccountInfoDao userThirdAccountInfoDao;

    @Override
    public WxMpXmlOutMessage handle(WxMpXmlMessage wxMessage,
                                    Map<String, Object> context, WxMpService weixinService,
                                    WxSessionManager sessionManager) throws WxErrorException {

        log.info("新关注用户 OPENID: " + wxMessage.getFromUser());

        // 获取微信用户基本信息
        try {
            WxMpUser userWxInfo = weixinService.getUserService()
                .userInfo(wxMessage.getFromUser(), null);
            if (userWxInfo != null) {
                log.info("新关注用户详情: {}", userWxInfo);
                UserThirdAccountInfoEntity mpAccount = userThirdAccountInfoDao.lambdaQuery()
                        .eq(UserThirdAccountInfoEntity::getThirdAccountPlatformId, userWxInfo.getUnionId())
                        .eq(UserThirdAccountInfoEntity::getChannel, Channel.WECHAT_PUBLIC_ACCOUNT.getValue())
                        .one();
                if (ObjectUtil.isNull(mpAccount)) {
                    mpAccount = new UserThirdAccountInfoEntity();
                    mpAccount.setChannel(Channel.WECHAT_PUBLIC_ACCOUNT.getValue())
                            .setThirdAccountUid(userWxInfo.getOpenId())
                            .setThirdAccountPlatformId(userWxInfo.getUnionId())
                            .setIsAttention(1);
                } else {
                    mpAccount.setIsAttention(1).setUpdateTime(new Date());
                }
                UserThirdAccountInfoEntity maAccount = userThirdAccountInfoDao.lambdaQuery()
                        .eq(UserThirdAccountInfoEntity::getThirdAccountPlatformId, userWxInfo.getUnionId())
                        .eq(UserThirdAccountInfoEntity::getChannel, Channel.WECHAT_MINI_PROGRAM.getValue())
                        .one();
                if (ObjectUtil.isNotNull(maAccount)) {
                    maAccount.setIsAttention(1).setUpdateTime(new Date());
                    mpAccount.setUserInfoCode(maAccount.getUserInfoCode());
                } else {
                    maAccount = BeanUtil.copyProperties(mpAccount, UserThirdAccountInfoEntity.class, "thirdAccountId");
                    maAccount.setChannel(Channel.WECHAT_MINI_PROGRAM.getValue());
                }
                userThirdAccountInfoDao.saveOrUpdate(mpAccount);

                if (StrUtil.isNotEmpty(maAccount.getUserInfoCode())) {
                    UserDTO userDTO = new UserDTO();
                    userDTO.setUserInfoCode(maAccount.getUserInfoCode())
                            .setChannel(maAccount.getChannel());
                    userRedisCache.deleteUserId(userDTO);
                    userDTO.setChannel(mpAccount.getChannel());
                    userRedisCache.deleteUserId(userDTO);
                }

            }
        } catch (WxErrorException e) {
            if (e.getError().getErrorCode() == 48001) {
                log.info("该公众号没有获取用户信息权限！");
            }
        }


        WxMpXmlOutMessage responseResult = null;
        try {
            responseResult = this.handleSpecial(wxMessage);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }

        if (responseResult != null) {
            return responseResult;
        }

        try {
            String content = "感谢关注，输入【客服】，可获取客服联系方式~";
            return new TextBuilder().build(content, wxMessage, weixinService);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }

        return null;
    }

    /**
     * 处理特殊请求，比如如果是扫码进来的，可以做相应处理
     */
    private WxMpXmlOutMessage handleSpecial(WxMpXmlMessage wxMessage)
        throws Exception {
        //TODO 暂时不用管
        return null;
    }

}
