package com.baqiandou.fruit.tool.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;

/**
 * 短信发送参数
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class UploadSignParam extends BaseParam {

    private Long timestamp;

    @NotEmpty(message = "签名不能为空")
    private String sign;
}
