package me.zhengjie.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import me.zhengjie.db.dao.OrderInfoDao;
import me.zhengjie.db.entity.OrderInfoEntity;
import me.zhengjie.db.mapper.OrderInfoMapper;
import org.springframework.stereotype.Service;

/**
 * 订单信息表(OrderInfo)表服务实现类
 *
 * @author surjur
 * @since 2021-12-13 09:55:45
 */
@Service
public class OrderInfoDaoImpl extends ServiceImpl<OrderInfoMapper, OrderInfoEntity> implements OrderInfoDao {

}
