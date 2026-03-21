package com.baqiandou.fruit.driver.service;

import com.baqiandou.fruit.common.param.BaseParam;
import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.driver.dto.DeviceInfoDTO;
import com.baqiandou.fruit.driver.param.DriverInfoParam;

public interface DeviceService {

    /**
     * 设备列表
     * @param baseParam
     * @return
     */
    GnPage<DeviceInfoDTO> deviceList(BaseParam baseParam);

    /**
     * 添加设备
     * @param driverInfoParam
     */
    void addDevice(DriverInfoParam driverInfoParam);

    /**
     * 解绑设备
     * @param driverInfoParam
     */
    void deleteDevice(DriverInfoParam driverInfoParam);
}
