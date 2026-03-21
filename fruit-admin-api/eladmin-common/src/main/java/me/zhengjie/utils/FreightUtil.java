package me.zhengjie.utils;

import cn.hutool.core.convert.Convert;
import me.zhengjie.db.dao.FreightTemplateDao;
import me.zhengjie.db.entity.FreightTemplateEntity;
import me.zhengjie.enums.FreightTemplateConditionEnum;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @author surjur
 */
@Component
public class FreightUtil {

    @Resource
    private FreightTemplateDao freightTemplateDao;

    public BigDecimal calculateFreight(BigDecimal forecastTotalAmount) {
        final BigDecimal[] accruingAmount = {BigDecimal.ZERO};
        //获取模板列表
        List<FreightTemplateEntity> freightTemplateEntityList = freightTemplateDao.lambdaQuery()
                .orderByAsc(FreightTemplateEntity::getRulePriority)
                .list();
        AtomicBoolean setUp = new AtomicBoolean(true);
        for (FreightTemplateEntity temp: freightTemplateEntityList) {
            //上限
            if (temp.getAccruingAmountsCeiling().compareTo(Convert.toBigDecimal(-1)) != 0) {
                if (FreightTemplateConditionEnum.XIAOYU.getValue().equals(temp.getCeilingCondition())) {
                    //如果订单总金额 >= 累计金额上限 不成立
                    if (forecastTotalAmount.compareTo(temp.getAccruingAmountsCeiling()) >= 0) {
                        setUp.set(false);
                    }
                } else if (FreightTemplateConditionEnum.XIAOYU_DENGYU.getValue().equals(temp.getCeilingCondition())) {
                    //如果订单总金额 > 累计金额上限 不成立
                    if (forecastTotalAmount.compareTo(temp.getAccruingAmountsCeiling()) > 0) {
                        setUp.set(false);
                    }
                }
            }
            //下限
            if (temp.getAccruingAmountsFloor().compareTo(Convert.toBigDecimal(-1)) != 0) {
                if (FreightTemplateConditionEnum.DAYU.getValue().equals(temp.getFloorCondition())) {
                    //如果订单总金额 <= 累计金额下限 不成立
                    if (forecastTotalAmount.compareTo(temp.getAccruingAmountsFloor()) <= 0) {
                        setUp.set(false);
                    }
                } else if (FreightTemplateConditionEnum.DAYU_DENGYU.getValue().equals(temp.getFloorCondition())) {
                    //如果订单总金额 < 累计金额下限 不成立
                    if (forecastTotalAmount.compareTo(temp.getAccruingAmountsFloor()) < 0) {
                        setUp.set(false);
                    }
                }
            }
            if (setUp.get()) {
                accruingAmount[0] = temp.getFreight();
                break;
            }
            setUp.set(true);
        }

        return accruingAmount[0];
    }
}
