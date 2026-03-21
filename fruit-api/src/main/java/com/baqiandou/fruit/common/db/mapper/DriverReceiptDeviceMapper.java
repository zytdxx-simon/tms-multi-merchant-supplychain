package com.baqiandou.fruit.common.db.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;
import com.baqiandou.fruit.common.db.entity.DriverReceiptDeviceEntity;

/**
 * 司机小票设备表(DriverReceiptDevice)表数据库访问层
 *
 * @author makejava
 * @since 2022-03-04 14:30:33
 */
@Repository
@Mapper
public interface DriverReceiptDeviceMapper extends BaseMapper<DriverReceiptDeviceEntity> {

}
