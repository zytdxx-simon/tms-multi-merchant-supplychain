package com.baqiandou.fruit.driver.dto;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class DeviceInfoDTO {

    private String driverInfoCode;

    private String deviceName;

    private String deviceSerialNumber;

    private String characteristicId;

    private String serviceId;
}
