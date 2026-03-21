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
 * 理货单操作日志(TallySheetOperationLog)表实体类
 *
 * @author surjur
 * @since 2022-03-09 11:27:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("tally_sheet_operation_log")
public class TallySheetOperationLogEntity extends Model<TallySheetOperationLogEntity> {
    /**
     * 理货单操作日志序号
     */
    @TableId(type = IdType.AUTO)
    private Integer tallySheetOperationLogId;

    /**
     * 理货单编号
     */
    private String tallySheetCode;

    /**
     * 商品类型 area区域商品 activity活动商品
     */
    private String goodsInfoType;

    /**
     * 区域(活动)商品编号
     */
    private String goodsInfoCode;

    /**
     * 操作人名字
     */
    private String operationPersonName;

    /**
     * 操作人联系号码
     */
    private String operationPersonPhone;

    /**
     * 动作，例如：审查、采集、校核
     */
    private String action;

    /**
     * 操作内容
     */
    private String operationContent;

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
        return this.tallySheetOperationLogId;
    }
}
