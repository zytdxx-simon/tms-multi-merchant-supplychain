package com.baqiandou.fruit.common.platform.weixin.response;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class AuthData {

    private String sessionKey;

    private String openId;

    private String unionId;
}
