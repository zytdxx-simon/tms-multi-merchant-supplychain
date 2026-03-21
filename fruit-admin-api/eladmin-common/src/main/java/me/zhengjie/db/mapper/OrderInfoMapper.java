package me.zhengjie.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import me.zhengjie.db.dto.OrderInfoQueryDto;
import me.zhengjie.db.dto.OrderInfoWithGoodsInfoDto;
import me.zhengjie.db.entity.OrderInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

/**
 * 订单信息表(OrderInfo)表数据库访问层
 *
 * @author surjur
 * @since 2021-12-13 09:55:45
 */
@Repository
@Mapper
public interface OrderInfoMapper extends BaseMapper<OrderInfoEntity> {

    @Select("<script>" +
            "SELECT DISTINCT oi.*," +
            " si.contact_name," +
            " si.contact_phone," +
            " si.store_name as store_info_name" +
            " FROM order_info oi" +
            " LEFT JOIN order_goods og ON oi.order_no = og.order_no" +
            " LEFT JOIN merchant_info mi ON oi.merchant_info_code = mi.merchant_info_code" +
            " LEFT JOIN store_info si ON oi.store_info_code = si.store_info_code" +
            " WHERE 1 = 1" +
            "<if test=\"param.orderNo != null and param.orderNo != ''\">" +
            "  AND oi.order_no LIKE  \"%\" #{param.orderNo} \"%\" " +
            "</if>" +
            "<if test=\"param.outTradeNo != null and param.outTradeNo != ''\">" +
            "  AND oi.out_trade_no LIKE  \"%\" #{param.outTradeNo} \"%\" " +
            "</if>" +
            "<if test=\"param.goodsInfoName != null and param.goodsInfoName != ''\">" +
            "  AND og.goods_name LIKE  \"%\" #{param.goodsInfoName} \"%\" " +
            "</if>" +
            "<if test=\"param.goodsInfoCode != null and param.goodsInfoCode != ''\">" +
            "  AND og.goods_temp_code LIKE  \"%\" #{param.goodsInfoCode} \"%\" " +
            "</if>" +
            "<if test=\"param.status != null and param.status != 0\">" +
            "  AND oi.status = #{param.status}" +
            "</if>" +
            "<if test=\"param.createTimeStart != null and param.createTimeEnd != null\">" +
            "  AND oi.create_time BETWEEN #{param.createTimeStart} AND #{param.createTimeEnd}" +
            "</if>" +
            "<if test=\"param.storeInfoName != null and param.storeInfoName != ''\">" +
            "  AND si.store_name LIKE  \"%\" #{param.storeInfoName} \"%\" " +
            "</if>" +
            "<if test=\"param.storeInfoCode != null and param.storeInfoCode != ''\">" +
            "  AND si.store_info_code LIKE  \"%\" #{param.storeInfoCode} \"%\" " +
            "</if>" +
            "<if test=\"param.loginAccount != null and param.loginAccount != ''\">" +
            "  AND mi.login_account LIKE  \"%\" #{param.loginAccount} \"%\" " +
            "</if>" +
            "<if test=\"param.merchantInfoCode != null and param.merchantInfoCode != ''\">" +
            "  AND mi.merchant_info_code LIKE  \"%\" #{param.merchantInfoCode} \"%\" " +
            "</if>" +
            "<if test=\"param.contactName != null and param.contactName != ''\">" +
            "  AND si.contact_name LIKE  \"%\" #{param.contactName} \"%\" " +
            "</if>" +
            "<if test=\"param.contactPhone != null and param.contactPhone != ''\">" +
            "  AND si.contact_phone LIKE  \"%\" #{param.contactPhone} \"%\" " +
            "</if>" +
            "<if test=\"param.cityCode != null and param.cityCode != ''\">" +
            "  AND si.city_code = #{param.cityCode}" +
            "</if>" +
            "ORDER BY oi.create_time DESC" +
            "</script>"
    )
    Page<OrderInfoWithGoodsInfoDto> list(@Param("page") Page<OrderInfoEntity> page, @Param("param") OrderInfoQueryDto param);

    @Select("<script>" +
            "SELECT COUNT(DISTINCT oi.order_info_id)" +
            " FROM order_info oi" +
            " LEFT JOIN order_goods og ON oi.order_no = og.order_no" +
            " LEFT JOIN merchant_info mi ON oi.merchant_info_code = mi.merchant_info_code" +
            " LEFT JOIN store_info si ON oi.store_info_code = si.store_info_code" +
            " WHERE 1 = 1" +
            "<if test=\"param.orderNo != null and param.orderNo != ''\">" +
            "  AND oi.order_no LIKE  \"%\" #{param.orderNo} \"%\" " +
            "</if>" +
            "<if test=\"param.outTradeNo != null and param.outTradeNo != ''\">" +
            "  AND oi.out_trade_no LIKE  \"%\" #{param.outTradeNo} \"%\" " +
            "</if>" +
            "<if test=\"param.goodsInfoName != null and param.goodsInfoName != ''\">" +
            "  AND og.goods_name LIKE  \"%\" #{param.goodsInfoName} \"%\" " +
            "</if>" +
            "<if test=\"param.goodsInfoCode != null and param.goodsInfoCode != ''\">" +
            "  AND og.goods_temp_code LIKE  \"%\" #{param.goodsInfoCode} \"%\" " +
            "</if>" +
            "<if test=\"param.status != null and param.status != 0\">" +
            "  AND oi.status = #{param.status}" +
            "</if>" +
            "<if test=\"param.createTimeStart != null and param.createTimeEnd != null\">" +
            "  AND oi.create_time BETWEEN #{param.createTimeStart} AND #{param.createTimeEnd}" +
            "</if>" +
            "<if test=\"param.storeInfoName != null and param.storeInfoName != ''\">" +
            "  AND si.store_name LIKE  \"%\" #{param.storeInfoName} \"%\" " +
            "</if>" +
            "<if test=\"param.storeInfoCode != null and param.storeInfoCode != ''\">" +
            "  AND si.store_info_code LIKE  \"%\" #{param.storeInfoCode} \"%\" " +
            "</if>" +
            "<if test=\"param.loginAccount != null and param.loginAccount != ''\">" +
            "  AND mi.login_account LIKE  \"%\" #{param.loginAccount} \"%\" " +
            "</if>" +
            "<if test=\"param.merchantInfoCode != null and param.merchantInfoCode != ''\">" +
            "  AND mi.merchant_info_code LIKE  \"%\" #{param.merchantInfoCode} \"%\" " +
            "</if>" +
            "<if test=\"param.contactName != null and param.contactName != ''\">" +
            "  AND si.contact_name LIKE  \"%\" #{param.contactName} \"%\" " +
            "</if>" +
            "<if test=\"param.contactPhone != null and param.contactPhone != ''\">" +
            "  AND si.contact_phone LIKE  \"%\" #{param.contactPhone} \"%\" " +
            "</if>" +
            "<if test=\"param.cityCode != null and param.cityCode != ''\">" +
            "  AND si.city_code = #{param.cityCode}" +
            "</if>" +
            "ORDER BY oi.create_time DESC" +
            "</script>"
    )
    Integer countOrder(@Param("param") OrderInfoQueryDto param);

    @Select("<script>" +
            "SELECT DISTINCT oi.*," +
            " si.store_name as store_info_name," +
            " si.contact_name," +
            " si.contact_phone," +
            " si.province," +
            " si.city," +
            " si.region," +
            " si.address," +
            " mi.login_account" +
            " FROM order_info oi" +
            " LEFT JOIN order_goods og ON oi.order_no = og.order_no" +
            " LEFT JOIN merchant_info mi ON oi.merchant_info_code = mi.merchant_info_code" +
            " LEFT JOIN store_info si ON oi.store_info_code = si.store_info_code" +
            " WHERE order_info_id = #{orderInfoId}" +
            "</script>"
    )
    OrderInfoWithGoodsInfoDto detail(@Param("orderInfoId") Integer orderInfoId);

    @Select("<script>" +
            "SELECT DISTINCT oi.*," +
            " si.store_name as store_info_name," +
            " si.contact_name," +
            " si.contact_phone," +
            " si.province," +
            " si.city," +
            " si.region," +
            " si.address," +
            " mi.login_account" +
            " FROM order_info oi" +
            " LEFT JOIN order_goods og ON oi.order_no = og.order_no" +
            " LEFT JOIN merchant_info mi ON oi.merchant_info_code = mi.merchant_info_code" +
            " LEFT JOIN store_info si ON oi.store_info_code = si.store_info_code" +
            " WHERE oi.order_no = #{orderInfoCode}" +
            "</script>"
    )
    OrderInfoWithGoodsInfoDto detailByCode(@Param("orderInfoCode") String orderInfoCode);
}
