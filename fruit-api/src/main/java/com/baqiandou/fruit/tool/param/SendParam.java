package com.baqiandou.fruit.tool.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import java.util.Map;

/**
 * 短信发送参数
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class SendParam extends BaseParam {

    /**
     * 内容类型 login_phone
     */
    @NotEmpty(message = "内容类型不能为空")
    private String type;

    @NotEmpty(message = "手机号码不能为空")
    private String phone;

    private Map<String, Object> contentParam;
}
