package com.baqiandou.fruit.common.db.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 司机小票设备表(DriverReceiptDevice)表实体类
 *
 * @author makejava
 * @since 2022-03-04 14:30:32
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("driver_receipt_device")
public class DriverReceiptDeviceEntity extends Model<DriverReceiptDeviceEntity> {
    /**
     * 司机小票设备序号
     */
    @TableId(type = IdType.AUTO)
    private Integer receiptDeviceId;

    private String driverInfoCode;

    private String deviceName;

    /**
     * 设备序列号
     */
    private String deviceSerialNumber;

    /**
     * 字符id
     */
    private String characteristicId;

    /**
     * 服务id
     */
    private String serviceId;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;


    /**
     * 获取主键值
     *
     * @return 主键值
     */
    @Override
    protected Serializable pkVal() {
        return this.receiptDeviceId;
    }
}
