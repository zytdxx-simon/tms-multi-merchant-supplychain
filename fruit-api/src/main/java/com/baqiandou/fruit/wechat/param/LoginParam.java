package com.baqiandou.fruit.wechat.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class LoginParam extends BaseParam {


    /**
     * 微信登录code
     */
    @NotEmpty(message = "code不能为空")
    private String code;

    /**
     * {@link com.baqiandou.fruit.user.enums.UserTypeEnum}
     */
    private String userType;
}
