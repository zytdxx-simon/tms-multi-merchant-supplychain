package me.zhengjie.modules.quartz.task;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import me.zhengjie.db.dao.OrderInfoDao;
import me.zhengjie.db.entity.OrderInfoEntity;
import me.zhengjie.enums.OrderInfoStatusEnum;
import me.zhengjie.modules.order.service.OrderInfoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * @author surjur <br/>
 * 执行订单的额外操作
 */
@Slf4j
@Component
public class CloseExpireOrderTask {

    @Value("${spring.profiles.active}")
    private String active;

    @Resource
    private OrderInfoDao orderInfoDao;

    @Resource
    private OrderInfoService orderInfoService;

    /**
     * 关闭超时10分钟的订单
     */
    @Transactional(rollbackFor = Exception.class)
    @Scheduled(fixedDelay = 1000*60) // 这个是延迟60秒。
    public void run() {
        final int closeOffset = -10; //这个是偏离10分钟。
        if (active.equals("local")) {
            return;
        }
        //比这个时间还小，说明订单过期了
        Calendar c = Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.MINUTE,closeOffset);
        String dateTimeS = new SimpleDateFormat( "yyyy-MM-dd HH:mm:ss").format(c.getTime());
        log.info("here datetime="+dateTimeS);
        List<OrderInfoEntity> orderList = orderInfoDao.lambdaQuery()
                .lt(OrderInfoEntity::getCreateTime, dateTimeS)
                .eq(OrderInfoEntity::getStatus, OrderInfoStatusEnum.TO_PAY_FREIGHT.getValue())
                .last("for update")
                .list();
        if (orderList.size() > 0) {
            orderList.forEach(order -> {
                order.setStatus(OrderInfoStatusEnum.CANCEL.getValue()).setUpdateTime(new Date());
                orderInfoDao.updateById(order);
                //释放库存和销量扣减
                orderInfoService.goodsStockFreeAndSaleSub(order.getOrderNo());
            });
        }
    }

}
