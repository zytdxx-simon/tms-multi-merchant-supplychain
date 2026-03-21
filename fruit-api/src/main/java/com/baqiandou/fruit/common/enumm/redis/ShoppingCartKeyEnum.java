package com.baqiandou.fruit.common.enumm.redis;

/**
 * 购物车相关redis key
 * @author surjur
 */

public enum ShoppingCartKeyEnum {
    /**
     * 绑定短信验证码
     * 购物车以当前门店为维度
     */
    SHOPPING_CART("shopping_cart:");

    /**
     * value
     */
    private String value;

    public String getValue() {
        return value;
    }

    private ShoppingCartKeyEnum(String value) {
        this.value = value;
    }
}
