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
 * 商户表(DriverInfo)表实体类
 *
 * @author surjur
 * @since 2022-03-10 11:17:29
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("driver_info")
public class DriverInfoEntity extends Model<DriverInfoEntity> {
    /**
     * 司机序号
     */
    @TableId(type = IdType.AUTO)
    private Integer driverInfoId;

    private String driverInfoCode;

    /**
     * 登录账号
     */
    private String loginAccount;

    /**
     * 用户基表id
     */
    private String userInfoCode;

    /**
     * 司机名字
     */
    private String driverName;

    /**
     * 司机联系电话
     */
    private String driverPhone;

    /**
     * 备注
     */
    private String remark;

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
        return this.driverInfoId;
    }
}
