package com.baqiandou.fruit.common.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baqiandou.fruit.common.db.entity.OrderGoodsEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 订单商品表(OrderGoods)表数据库访问层
 *
 * @author surjur
 * @since 2021-11-30 15:12:13
 */
@Repository
@Mapper
public interface OrderGoodsMapper extends BaseMapper<OrderGoodsEntity> {

}
