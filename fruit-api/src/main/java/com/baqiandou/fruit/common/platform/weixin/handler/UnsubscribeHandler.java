package com.baqiandou.fruit.common.platform.weixin.handler;

import cn.hutool.core.util.StrUtil;
import com.baqiandou.fruit.common.cache.UserRedisCache;
import com.baqiandou.fruit.common.db.dao.UserThirdAccountInfoDao;
import com.baqiandou.fruit.common.db.entity.UserThirdAccountInfoEntity;
import com.baqiandou.fruit.common.enumm.Channel;
import com.baqiandou.fruit.user.dto.UserDTO;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.session.WxSessionManager;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @author Binary Wang(https://github.com/binarywang)
 */
@Slf4j
@Component
public class UnsubscribeHandler extends AbstractHandler {

    @Resource
    private UserThirdAccountInfoDao thirdAccountDao;

    @Resource
    private UserRedisCache userRedisCache;

    @Override
    public WxMpXmlOutMessage handle(WxMpXmlMessage wxMessage,
                                    Map<String, Object> context, WxMpService wxMpService,
                                    WxSessionManager sessionManager) {
        String openId = wxMessage.getFromUser();
        log.info("取消关注用户 OPENID: " + openId);
        //取消关注处理
        //可以更新本地数据库为取消关注状态
        UserThirdAccountInfoEntity userThirdAccountInfoEntity = thirdAccountDao.lambdaQuery()
                .eq(UserThirdAccountInfoEntity::getThirdAccountUid, openId)
                .one();
        thirdAccountDao.lambdaUpdate()
                .eq(UserThirdAccountInfoEntity::getThirdAccountPlatformId, userThirdAccountInfoEntity.getThirdAccountPlatformId())
                .set(UserThirdAccountInfoEntity::getIsAttention, 0)
                .update();

        if (StrUtil.isNotEmpty(userThirdAccountInfoEntity.getUserInfoCode())) {
            UserDTO userDTO = new UserDTO();
            userDTO.setUserInfoCode(userThirdAccountInfoEntity.getUserInfoCode())
                    .setChannel(userThirdAccountInfoEntity.getChannel());
            userRedisCache.deleteUserId(userDTO);
            userDTO.setChannel(Channel.WECHAT_MINI_PROGRAM.getValue());
            userRedisCache.deleteUserId(userDTO);
        }


        return null;
    }

}
