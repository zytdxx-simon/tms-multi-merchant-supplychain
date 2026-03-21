package com.baqiandou.fruit.common.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baqiandou.fruit.common.db.dao.OrderInfoDao;
import com.baqiandou.fruit.common.db.entity.OrderInfoEntity;
import com.baqiandou.fruit.common.db.mapper.OrderInfoMapper;
import org.springframework.stereotype.Service;

/**
 * 订单信息表(OrderInfo)表服务实现类
 *
 * @author surjur
 * @since 2021-12-02 19:25:39
 */
@Service
public class OrderInfoDaoImpl extends ServiceImpl<OrderInfoMapper, OrderInfoEntity> implements OrderInfoDao {

}
