package com.baqiandou.fruit.driver.controller;

import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.param.BaseParam;
import com.baqiandou.fruit.common.util.JsonResult;
import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.driver.dto.DeviceInfoDTO;
import com.baqiandou.fruit.driver.param.DriverInfoParam;
import com.baqiandou.fruit.driver.service.DeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;


@RestController
@RequestMapping(value = "/driver")
@Validated
@Slf4j
public class DeviceController {

    @Resource
    private DeviceService deviceService;


    /**
     * 查询设备列表
     */
    @PostMapping("/deviceList")
    public JsonResult deviceList(@RequestBody @Valid BaseParam baseParam) {

        GnPage<DeviceInfoDTO> deviceInfoDTOList = deviceService.deviceList(baseParam);

        return JsonResult.success(deviceInfoDTOList);
    }

    /**
     * 绑定设备
     */
    @PostMapping("/addDevice")
    public JsonResult addDevice(@RequestBody @Valid DriverInfoParam driverInfoParam) {
        //查询设备列表
        GnPage<DeviceInfoDTO> deviceInfoDTOList = deviceService.deviceList(driverInfoParam);

        //判断是否已绑定设备
        if (deviceInfoDTOList.getTotal() > 0) {
            throw new BizException("已绑定设备");
        }
        deviceService.addDevice(driverInfoParam);

        return JsonResult.success();
    }

    /**
     * 解绑设备并刷新
     */
    @PostMapping("/deleteDevice")
    public JsonResult deleteDevice(@RequestBody @Valid DriverInfoParam driverInfoParam) {
        deviceService.deleteDevice(driverInfoParam);

        return JsonResult.success();
    }


}
