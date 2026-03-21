package com.baqiandou.fruit.common.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baqiandou.fruit.common.db.dao.OrderGoodsDao;
import com.baqiandou.fruit.common.db.entity.OrderGoodsEntity;
import com.baqiandou.fruit.common.db.mapper.OrderGoodsMapper;
import org.springframework.stereotype.Service;

/**
 * 订单商品表(OrderGoods)表服务实现类
 *
 * @author surjur
 * @since 2021-11-30 15:12:13
 */
@Service
public class OrderGoodsDaoImpl extends ServiceImpl<OrderGoodsMapper, OrderGoodsEntity> implements OrderGoodsDao {

}
