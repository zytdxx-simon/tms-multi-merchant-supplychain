package me.zhengjie.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import me.zhengjie.db.dto.OrderAfterSaleQueryDto;
import me.zhengjie.db.entity.OrderAfterSaleEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

/**
 * 订单售后表(OrderAfterSale)表数据库访问层
 *
 * @author surjur
 * @since 2021-12-21 12:00:44
 */
@Repository
@Mapper
public interface OrderAfterSaleMapper extends BaseMapper<OrderAfterSaleEntity> {

    @Select("<script>" +
            "SELECT DISTINCT oas.*" +
            " FROM order_after_sale oas" +
            " LEFT JOIN order_info oi ON oas.order_no = oi.order_no" +
            " LEFT JOIN merchant_info mi ON oi.merchant_info_code = mi.merchant_info_code" +
            " LEFT JOIN store_info si ON oi.store_info_code = si.store_info_code" +
            " WHERE 1 = 1" +
            "<if test=\"param.orderNo != null and param.orderNo != ''\">" +
            "  AND oas.order_no LIKE  \"%\" #{param.orderNo} \"%\" " +
            "</if>" +
            "<if test=\"param.goodsInfoName != null and param.goodsInfoName != ''\">" +
            "  AND oas.goods_name LIKE  \"%\" #{param.goodsInfoName} \"%\" " +
            "</if>" +
            "<if test=\"param.goodsInfoCode != null and param.goodsInfoCode != ''\">" +
            "  AND oas.goods_info_code LIKE  \"%\" #{param.goodsInfoCode} \"%\" " +
            "</if>" +
            "<if test=\"param.status != null and param.status != 0\">" +
            "  AND oas.status = #{param.status}" +
            "</if>" +
            "<if test=\"param.createTimeStart != null and param.createTimeEnd != null\">" +
            "  AND oas.create_time BETWEEN #{param.createTimeStart} AND #{param.createTimeEnd}" +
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
            "ORDER BY oas.create_time DESC" +
            "</script>"
    )
    Page<OrderAfterSaleEntity> list(@Param("page") Page<OrderAfterSaleEntity> page, @Param("param") OrderAfterSaleQueryDto param);

    @Select("<script>" +
            "SELECT COUNT(DISTINCT oas.order_after_sale_id)" +
            " FROM order_after_sale oas" +
            " LEFT JOIN order_info oi ON oas.order_no = oi.order_no" +
            " LEFT JOIN merchant_info mi ON oi.merchant_info_code = mi.merchant_info_code" +
            " LEFT JOIN store_info si ON oi.store_info_code = si.store_info_code" +
            " WHERE 1 = 1" +
            "<if test=\"param.orderNo != null and param.orderNo != ''\">" +
            "  AND oas.order_no LIKE  \"%\" #{param.orderNo} \"%\" " +
            "</if>" +
            "<if test=\"param.goodsInfoName != null and param.goodsInfoName != ''\">" +
            "  AND oas.goods_name LIKE  \"%\" #{param.goodsInfoName} \"%\" " +
            "</if>" +
            "<if test=\"param.goodsInfoCode != null and param.goodsInfoCode != ''\">" +
            "  AND oas.goods_info_code LIKE  \"%\" #{param.goodsInfoCode} \"%\" " +
            "</if>" +
            "<if test=\"param.status != null and param.status != 0\">" +
            "  AND oas.status = #{param.status}" +
            "</if>" +
            "<if test=\"param.createTimeStart != null and param.createTimeEnd != null\">" +
            "  AND oas.create_time BETWEEN #{param.createTimeStart} AND #{param.createTimeEnd}" +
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
            "ORDER BY oas.create_time DESC" +
            "</script>"
    )
    Integer countOrderAfterSale(@Param("param") OrderAfterSaleQueryDto param);
}
