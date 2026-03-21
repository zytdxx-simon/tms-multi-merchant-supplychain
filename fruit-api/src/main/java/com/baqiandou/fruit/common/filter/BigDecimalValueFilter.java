package com.baqiandou.fruit.common.filter;

import com.alibaba.fastjson.serializer.ValueFilter;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author surjur
 */
public class BigDecimalValueFilter implements ValueFilter {

    @Override
    public Object process(Object object, String name, Object value) {
        if(value instanceof BigDecimal) {
            return ((BigDecimal) value).setScale(2, RoundingMode.HALF_UP);
        }
        return value;
    }
}
