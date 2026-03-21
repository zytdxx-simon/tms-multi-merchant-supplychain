package me.zhengjie.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import me.zhengjie.db.dao.OrderAfterSaleDao;
import me.zhengjie.db.entity.OrderAfterSaleEntity;
import me.zhengjie.db.mapper.OrderAfterSaleMapper;
import org.springframework.stereotype.Service;

/**
 * 订单售后表(OrderAfterSale)表服务实现类
 *
 * @author surjur
 * @since 2021-12-21 12:00:44
 */
@Service
public class OrderAfterSaleDaoImpl extends ServiceImpl<OrderAfterSaleMapper, OrderAfterSaleEntity> implements OrderAfterSaleDao {

}
