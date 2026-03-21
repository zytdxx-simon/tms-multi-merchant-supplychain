package com.baqiandou.fruit.driver.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;

@Data
@Accessors(chain = true)
public class DriverInfoParam extends BaseParam {

    @NotEmpty(message = "设备名称不能为空")
    private String deviceName;

    @NotEmpty(message = "设备序列号不能为空")
    private String deviceSerialNumber;

//    @NotEmpty(message = "characteristicId不能为空")
    private String characteristicId;

//    @NotEmpty(message = "serviceId不能为空")
    private String serviceId;

}
