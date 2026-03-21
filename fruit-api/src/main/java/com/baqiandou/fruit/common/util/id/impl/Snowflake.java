package com.baqiandou.fruit.common.util.id.impl;

import com.baomidou.mybatisplus.core.toolkit.Sequence;
import com.baqiandou.fruit.common.util.id.IdGenerator;
import org.springframework.stereotype.Component;

/**
 * 生成全局唯一long型id
 *
 * @author surjur
 */
@Component
public final class Snowflake implements IdGenerator {

    private Sequence sequence;

    public Snowflake() {
        sequence = new Sequence();
    }

    public Snowflake(long workerId, long datacenterId) {
        sequence = new Sequence(workerId, datacenterId);
    }

    @Override
    public synchronized long id() {
        return sequence.nextId();
    }

    @Override
    public synchronized String idString() {
        return String.valueOf(id());
    }

}
