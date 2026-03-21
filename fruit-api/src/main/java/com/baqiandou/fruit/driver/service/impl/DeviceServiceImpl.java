package com.baqiandou.fruit.driver.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baqiandou.fruit.common.db.dao.DriverInfoDao;
import com.baqiandou.fruit.common.db.dao.DriverReceiptDeviceDao;
import com.baqiandou.fruit.common.db.entity.DriverInfoEntity;
import com.baqiandou.fruit.common.db.entity.DriverReceiptDeviceEntity;
import com.baqiandou.fruit.common.param.BaseParam;
import com.baqiandou.fruit.common.util.ShiroUtil;
import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.driver.dto.DeviceInfoDTO;
import com.baqiandou.fruit.driver.param.DriverInfoParam;
import com.baqiandou.fruit.driver.service.DeviceService;
import com.baqiandou.fruit.user.dto.UserDTO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@Service
public class DeviceServiceImpl implements DeviceService {

    @Resource
    private DriverInfoDao driverInfoDao;

    @Resource
    private DriverReceiptDeviceDao driverReceiptDeviceDao;


    @Override
    public GnPage<DeviceInfoDTO> deviceList(BaseParam baseParam) {
        //获取用户信息
        UserDTO userDTO = ShiroUtil.getUser();

        //根据用户信息获取DriverInfoCode
        LambdaQueryWrapper<DriverInfoEntity> lambdaQueryWrapper = Wrappers.lambdaQuery();
        lambdaQueryWrapper.eq(DriverInfoEntity::getDriverInfoCode, userDTO.getUserInfoCode());
        DriverInfoEntity driverInfoEntity = driverInfoDao.getOne(lambdaQueryWrapper);
        String driverInfoCode = driverInfoEntity.getDriverInfoCode();

        //根据DriverInfoCode获取设备列表并分页
        LambdaQueryWrapper<DriverReceiptDeviceEntity> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(DriverReceiptDeviceEntity::getDriverInfoCode, driverInfoCode);
        Page<DriverReceiptDeviceEntity> page = driverReceiptDeviceDao.page(baseParam.ofPage(), queryWrapper);
        List<DeviceInfoDTO> deviceInfoDTOList = new ArrayList<>();
        page.getRecords().forEach(driverReceiptDeviceEntity -> {
            deviceInfoDTOList.add(BeanUtil.toBean(driverReceiptDeviceEntity, DeviceInfoDTO.class));
        });

        return new GnPage<>(page.getTotal(), deviceInfoDTOList);
    }

    @Override
    public void addDevice(DriverInfoParam driverInfoParam) {
        //获取用户信息
        UserDTO userDTO = ShiroUtil.getUser();

        //根据用户信息查询司机信息
        DriverInfoEntity driverInfoEntity = driverInfoDao.lambdaQuery()
                .eq(DriverInfoEntity::getDriverInfoCode, userDTO.getUserInfoCode()).one();

        //根据司机、设备信息添加设备
        DriverReceiptDeviceEntity driverReceiptDeviceEntity = new DriverReceiptDeviceEntity();
        driverReceiptDeviceEntity.setDriverInfoCode(driverInfoEntity.getDriverInfoCode());
        driverReceiptDeviceEntity.setDeviceName(driverInfoParam.getDeviceName());
        driverReceiptDeviceEntity.setDeviceSerialNumber(driverInfoParam.getDeviceSerialNumber());
        driverReceiptDeviceEntity.setCharacteristicId(driverInfoParam.getCharacteristicId());
        driverReceiptDeviceEntity.setServiceId(driverInfoParam.getServiceId());
        driverReceiptDeviceEntity.setCreateTime(new Date());
        driverReceiptDeviceEntity.setUpdateTime(new Date());
        driverReceiptDeviceEntity.insert();
    }

    @Override
    public void deleteDevice(DriverInfoParam driverInfoParam) {
        //获取用户信息
        UserDTO userDTO = ShiroUtil.getUser();

        //根据用户信息获取设备信息
        LambdaQueryWrapper<DriverReceiptDeviceEntity> lambdaQueryWrapper = Wrappers.lambdaQuery();
        lambdaQueryWrapper.eq(DriverReceiptDeviceEntity::getDriverInfoCode, userDTO.getUserInfoCode());
        DriverReceiptDeviceEntity driverReceiptDeviceEntity = driverReceiptDeviceDao.getOne(lambdaQueryWrapper);

        //如果设备信息不为空则删除设备
        LambdaQueryWrapper<DriverReceiptDeviceEntity> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(DriverReceiptDeviceEntity::getDeviceName, driverInfoParam.getDeviceName())
                .eq(DriverReceiptDeviceEntity::getDeviceSerialNumber, driverInfoParam.getDeviceSerialNumber());
        driverReceiptDeviceEntity.delete(queryWrapper);
    }
}
