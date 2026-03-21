package com.baqiandou.fruit.order.job;

import cn.hutool.core.util.StrUtil;
import com.baqiandou.fruit.common.db.dao.TallySheetDao;
import com.baqiandou.fruit.common.db.entity.TallySheetEntity;
import com.baqiandou.fruit.common.platform.constant.PayConstant;
import com.baqiandou.fruit.common.platform.request.RefundRequest;
import com.baqiandou.fruit.common.platform.response.PayResponse;
import com.baqiandou.fruit.common.platform.weixin.impl.WeixinPay;
import com.baqiandou.fruit.common.util.LogUtil;
import com.baqiandou.fruit.order.enums.TallySheetRefundFreightAmountStatusEnum;
import com.baqiandou.fruit.order.enums.TallySheetStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author surjur <br/>
 * 完结的理货单退款操作,暂时手动退款，所以自动退款脚本先停止
 */
@Slf4j
@Component
public class TallySheetCompleteRefundTask {

    @Value("${wx.pay.tally-sheet-refund-notify-url}")
    private String tallySheetRefundNotifyUrl;

    @Resource
    private TallySheetDao tallySheetDao;

    @Resource
    private WeixinPay weixinPay;

    @Resource
    private LogUtil logUtil;

    /**
     * 如果 已完结的理货单已付运费金额 > 需付运费金额 需要进行退款 金额为 已付运费金额 - 需付运费金额
     */
//    @Scheduled(fixedDelay = 10000)
    public void run() {
        List<TallySheetEntity> tallySheetEntityList = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getStatus, TallySheetStatusEnum.COMPLETED.getValue())
                .eq(TallySheetEntity::getRefundFreightAmountStatus, TallySheetRefundFreightAmountStatusEnum.NO_REFUND.getValue())
                .gt(TallySheetEntity::getActualFreightAmount, BigDecimal.ZERO)
                .eq(TallySheetEntity::getRefundFreightAmount, BigDecimal.ZERO)
                .list();
        tallySheetEntityList.forEach(tallySheetEntity -> {
            if (StrUtil.isEmpty(tallySheetEntity.getPaidFreightOrderNo())) {
                return;
            }
            try {
                RefundRequest refundRequest = new RefundRequest();
                refundRequest.setOrderAmount(tallySheetEntity.getActualFreightAmount())
                        .setOrderNo(tallySheetEntity.getPaidFreightOrderNo())
                        .setAmount(tallySheetEntity.getActualFreightAmount().subtract(tallySheetEntity.getNeedFreightAmount()))
                        .setRefundNotifyUrl(tallySheetRefundNotifyUrl);
                PayResponse payResponse = weixinPay.refund(refundRequest);
                if (!payResponse.getCode().equals(PayConstant.SUCCESS_NUM_VALUE)) {
                    logUtil.sendCustomLog("TallySheetCompleteRefundTask.run.weixinPay.refund", refundRequest, payResponse, null);
                }
            } catch (Exception e) {
                logUtil.sendCustomLog("TallySheetCompleteRefundTask.run.Exception", tallySheetEntity, null, e);
            }
        });
    }

}
