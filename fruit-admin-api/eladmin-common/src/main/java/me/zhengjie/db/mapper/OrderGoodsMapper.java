package me.zhengjie.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.zhengjie.db.entity.OrderGoodsEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 订单商品表(OrderGoods)表数据库访问层
 *
 * @author surjur
 * @since 2021-12-13 10:45:09
 */
@Repository
@Mapper
public interface OrderGoodsMapper extends BaseMapper<OrderGoodsEntity> {

}
