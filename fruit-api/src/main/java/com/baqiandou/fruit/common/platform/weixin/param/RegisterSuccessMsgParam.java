package com.baqiandou.fruit.common.platform.weixin.param;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class RegisterSuccessMsgParam {

    /**
     * 粉丝昵称
     */
    private String fansNickname;

    /**
     * 粉丝ID
     */
    private String fansId;

    /**
     * 用户id
     */
    private String userInfoCode;
}
