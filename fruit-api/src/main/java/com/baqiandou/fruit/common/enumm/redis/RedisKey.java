package com.baqiandou.fruit.common.enumm.redis;

/**
 * @author surjur
 */

public enum RedisKey {

    /**
     * id
     */
    ID_USER("id_user_"),

    /**
     * 微信小程序 session key prefix
     */
    SESSION_KEY_PREFIX("wxma_session_key:"),

    /**
     * 订单退款失败备份列表
     */
    ORDER_REFUND_FAIL_BACKUP_LIST("order_refund_fail_backup_list");

    /**
     * value
     */
    private String value;

    public String getValue() {
        return value;
    }

    private RedisKey(String value) {
        this.value = value;
    }
}
