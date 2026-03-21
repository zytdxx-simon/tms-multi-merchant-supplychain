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

/**
 * 开通区域表(OpenCity)表实体类
 *
 * @author surjur
 * @since 2021-11-17 10:26:11
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("open_city")
public class OpenCityEntity extends Model<OpenCityEntity> {
    /**
     * 开通区域id
     */
    @TableId(type = IdType.AUTO)
    private Integer openCityId;

    /**
     * 上级code
     */
    private String parentCode;

    /**
     * 省名称
     */
    private String name;

    /**
     * 省code
     */
    private String code;


    /**
     * 获取主键值
     *
     * @return 主键值
     */
    @Override
    protected Serializable pkVal() {
        return this.openCityId;
    }
}
