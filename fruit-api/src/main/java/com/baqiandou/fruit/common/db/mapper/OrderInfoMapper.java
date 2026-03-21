package com.baqiandou.fruit.common.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baqiandou.fruit.common.db.entity.OrderInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

/**
 * 订单信息表(OrderInfo)表数据库访问层
 * need_fore_pay_amount
 * @author surjur
 * @since 2021-12-02 19:25:39
 */
@Repository
@Mapper
public interface OrderInfoMapper extends BaseMapper<OrderInfoEntity> {

    /**
     * 当天某门店已付款的订单实付总金额
     * @param storeInfoCode
     * @return
     */
    @Select("<script>" +
            " SELECT  IFNULL(SUM(real_pay_amount), 0.00)" +
            " FROM order_info\n" +
            " WHERE store_info_code = #{storeInfoCode}" +
            " AND status = 2" +
            " AND create_time > DATE_FORMAT(NOW(), '%Y-%m-%d')" +
            "</script>")
    BigDecimal sumTodayOrderTotalRealPayAmount(@Param("storeInfoCode") String storeInfoCode);

    /**
     * 当天某门店已付款的运费
     * @param storeInfoCode
     * @return
     */
    @Select("<script>" +
            " SELECT  IFNULL(SUM(freight_amount), 0.00)" +
            " FROM order_info\n" +
            " WHERE store_info_code = #{storeInfoCode}" +
            " AND status = 2" +
            " AND create_time > DATE_FORMAT(NOW(), '%Y-%m-%d')" +
            "</script>")
    BigDecimal sumTodayOrderTotalFreight(@Param("storeInfoCode") String storeInfoCode);

}
