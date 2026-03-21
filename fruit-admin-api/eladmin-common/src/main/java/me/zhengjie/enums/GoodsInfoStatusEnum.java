package me.zhengjie.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author surjur
 */
@AllArgsConstructor
public enum GoodsInfoStatusEnum {

    /**
     * 已上架
     */
    HAS_BEEN_ON(1),

    /**
     * 已下架
     */
    HAS_BEEN_OFF(2),

    /**
     * 已售罄
     * 不是真实存在的状态，判断库存是否为0
     */
    HAS_BEEN_SOLD_OUT(3);

    @Getter
    private Integer value;
}
