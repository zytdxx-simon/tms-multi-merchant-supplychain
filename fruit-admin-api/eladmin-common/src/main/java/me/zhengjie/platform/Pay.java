package me.zhengjie.platform;

import me.zhengjie.platform.request.RefundRequest;
import me.zhengjie.platform.request.TransferRequest;
import me.zhengjie.platform.request.UnifiedTradeRequest;
import me.zhengjie.platform.response.PayResponse;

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
