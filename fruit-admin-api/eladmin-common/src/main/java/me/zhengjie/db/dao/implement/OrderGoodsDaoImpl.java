package me.zhengjie.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import me.zhengjie.db.dao.OrderGoodsDao;
import me.zhengjie.db.entity.OrderGoodsEntity;
import me.zhengjie.db.mapper.OrderGoodsMapper;
import org.springframework.stereotype.Service;

/**
 * 订单商品表(OrderGoods)表服务实现类
 *
 * @author surjur
 * @since 2021-12-13 10:45:09
 */
@Service
public class OrderGoodsDaoImpl extends ServiceImpl<OrderGoodsMapper, OrderGoodsEntity> implements OrderGoodsDao {

}
