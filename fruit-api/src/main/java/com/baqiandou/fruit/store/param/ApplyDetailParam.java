package com.baqiandou.fruit.store.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class ApplyDetailParam extends BaseParam {


    /**
     * 登录方式
     * {@link com.baqiandou.fruit.user.enums.LoginTypeEnum}
     */
    @NotEmpty(message = "申请单号不能为空")
    private String applyCode;

}
