package com.baqiandou.fruit.common.platform;

import com.baqiandou.fruit.common.platform.request.RefundRequest;
import com.baqiandou.fruit.common.platform.request.TransferRequest;
import com.baqiandou.fruit.common.platform.request.UnifiedTradeRequest;
import com.baqiandou.fruit.common.platform.response.PayResponse;

/**
 * @author surjur
 */
public interface Pay {

    /**
     * 统一支付
     * @return PayResponse
     */
    PayResponse unifiedTrade(UnifiedTradeRequest unifiedTradeRequest);

    /**
     * 统一退款
     * @return PayResponse
     */
    PayResponse refund(RefundRequest refundRequest);

    /**
     * 转账
     * @param param
     * @return PayResponse
     */
    PayResponse transfer(TransferRequest param);
}
