package me.zhengjie.db.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 运费模板(FreightTemplate)表实体类
 *
 * @author surjur
 * @since 2021-12-22 15:15:09
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("freight_template")
public class FreightTemplateEntity extends Model<FreightTemplateEntity> {
    /**
     * 运费模板序号
     */
    @TableId(type = IdType.AUTO)
    private Integer freightTemplateId;

    /**
     * 下限条件
     */
    private String floorCondition;

    /**
     * 累计金额下限
     */
    private BigDecimal accruingAmountsFloor;

    /**
     * 上限条件
     */
    private String ceilingCondition;

    /**
     * 累计金额上限
     */
    private BigDecimal accruingAmountsCeiling;

    /**
     * 运费
     */
    private BigDecimal freight;

    /**
     * 规则权重，越小越先考虑
     */
    private Integer rulePriority;


    /**
     * 获取主键值
     *
     * @return 主键值
     */
    @Override
    protected Serializable pkVal() {
        return this.freightTemplateId;
    }
}
