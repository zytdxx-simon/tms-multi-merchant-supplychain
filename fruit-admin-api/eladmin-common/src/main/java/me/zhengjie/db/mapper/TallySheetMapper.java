package me.zhengjie.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import me.zhengjie.db.dto.TallySheetQueryDto;
import me.zhengjie.db.dto.TallySheetWithGoodsInfoDto;
import me.zhengjie.db.entity.TallySheetEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

/**
 * 理货单(后台)/送货单(司机)/收货单(用户)(TallySheet)表数据库访问层
 *
 * @author surjur
 * @since 2021-12-13 13:49:38
 */
@Repository
@Mapper
public interface TallySheetMapper extends BaseMapper<TallySheetEntity> {

    @Select("<script>" +
            "SELECT DISTINCT ts.*" +
            " FROM tally_sheet ts" +
            " LEFT JOIN tally_sheet_goods tsg ON ts.tally_sheet_code = tsg.tall_sheet_code" +
            " LEFT JOIN order_info oi ON ts.tally_sheet_code = oi.tally_sheet_code" +
            " LEFT JOIN merchant_info mi ON ts.merchant_info_code = mi.merchant_info_code" +
            " WHERE 1 = 1" +
            "<if test=\"param.orderNo != null and param.orderNo != ''\">" +
            " AND oi.order_no LIKE  \"%\" #{param.orderNo} \"%\" " +
            "</if>" +
            "<if test=\"param.tallySheetCode != null and param.tallySheetCode != ''\">" +
            " AND ts.tally_sheet_code LIKE  \"%\" #{param.tallySheetCode} \"%\" " +
            "</if>" +
            "<if test=\"param.goodsInfoName != null and param.goodsInfoName != ''\">" +
            "  AND tsg.goods_name LIKE  \"%\" #{param.goodsInfoName} \"%\" " +
            "</if>" +
            "<if test=\"param.goodsInfoCode != null and param.goodsInfoCode != ''\">" +
            "  AND tsg.goods_temp_code LIKE  \"%\" #{param.goodsInfoCode} \"%\" " +
            "</if>" +
            "<if test=\"param.createTimeStart != null and param.createTimeEnd != null\">" +
            "  AND ts.create_time BETWEEN #{param.createTimeStart} AND #{param.createTimeEnd}" +
            "</if>" +
            "<if test=\"param.storeInfoName != null and param.storeInfoName != ''\">" +
            "  AND ts.store_name LIKE  \"%\" #{param.storeInfoName} \"%\" " +
            "</if>" +
            "<if test=\"param.storeInfoCode != null and param.storeInfoCode != ''\">" +
            "  AND ts.store_info_code LIKE  \"%\" #{param.storeInfoCode} \"%\" " +
            "</if>" +
            "<if test=\"param.loginAccount != null and param.loginAccount != ''\">" +
            "  AND mi.login_account LIKE  \"%\" #{param.loginAccount} \"%\" " +
            "</if>" +
            "<if test=\"param.merchantInfoCode != null and param.merchantInfoCode != ''\">" +
            "  AND ts.merchant_info_code LIKE  \"%\" #{param.merchantInfoCode} \"%\" " +
            "</if>" +
            "<if test=\"param.contactName != null and param.contactName != ''\">" +
            "  AND ts.store_contact_name LIKE  \"%\" #{param.contactName} \"%\" " +
            "</if>" +
            "<if test=\"param.contactPhone != null and param.contactPhone != ''\">" +
            "  AND ts.store_contact_phone LIKE  \"%\" #{param.contactPhone} \"%\" " +
            "</if>" +
            "<if test=\"param.deliveryName != null and param.deliveryName != ''\">" +
            " AND ts.delivery_name LIKE  \"%\" #{param.deliveryName} \"%\" " +
            "</if>" +
            "<if test=\"param.deliveryPhone != null and param.deliveryPhone != ''\">" +
            " AND ts.delivery_phone LIKE  \"%\" #{param.deliveryPhone} \"%\" " +
            "</if>" +
            "<if test=\"param.cityCode != null and param.cityCode != ''\">" +
            "  AND ts.city_code = #{param.cityCode}" +
            "</if>" +
            "<if test=\"param.status != null and param.status != 0\">" +
            "  AND ts.status = #{param.status}" +
            "</if>" +
            "ORDER BY tally_sheet_code desc, ts.deliver_memo" +
            "</script>"
    )
    Page<TallySheetEntity> list(@Param("page") Page<TallySheetEntity> page, @Param("param") TallySheetQueryDto param);

    @Select("<script>" +
            "SELECT COUNT(DISTINCT ts.tally_sheet_id)" +
            " FROM tally_sheet ts" +
            " LEFT JOIN tally_sheet_goods tsg ON ts.tally_sheet_code = tsg.tall_sheet_code" +
            " LEFT JOIN order_info oi ON ts.tally_sheet_code = oi.tally_sheet_code" +
            " LEFT JOIN merchant_info mi ON ts.merchant_info_code = mi.merchant_info_code" +
            " WHERE 1 = 1" +
            "<if test=\"param.orderNo != null and param.orderNo != ''\">" +
            " AND oi.order_no LIKE  \"%\" #{param.orderNo} \"%\" " +
            "</if>" +
            "<if test=\"param.tallySheetCode != null and param.tallySheetCode != ''\">" +
            " AND ts.tally_sheet_code LIKE  \"%\" #{param.tallySheetCode} \"%\" " +
            "</if>" +
            "<if test=\"param.goodsInfoName != null and param.goodsInfoName != ''\">" +
            "  AND tsg.goods_name LIKE  \"%\" #{param.goodsInfoName} \"%\" " +
            "</if>" +
            "<if test=\"param.goodsInfoCode != null and param.goodsInfoCode != ''\">" +
            "  AND tsg.goods_temp_code LIKE  \"%\" #{param.goodsInfoCode} \"%\" " +
            "</if>" +
            "<if test=\"param.createTimeStart != null and param.createTimeEnd != null\">" +
            "  AND ts.create_time BETWEEN #{param.createTimeStart} AND #{param.createTimeEnd}" +
            "</if>" +
            "<if test=\"param.storeInfoName != null and param.storeInfoName != ''\">" +
            "  AND ts.store_name LIKE  \"%\" #{param.storeInfoName} \"%\" " +
            "</if>" +
            "<if test=\"param.storeInfoCode != null and param.storeInfoCode != ''\">" +
            "  AND ts.store_info_code LIKE  \"%\" #{param.storeInfoCode} \"%\" " +
            "</if>" +
            "<if test=\"param.loginAccount != null and param.loginAccount != ''\">" +
            "  AND mi.login_account LIKE  \"%\" #{param.loginAccount} \"%\" " +
            "</if>" +
            "<if test=\"param.merchantInfoCode != null and param.merchantInfoCode != ''\">" +
            "  AND ts.merchant_info_code LIKE  \"%\" #{param.merchantInfoCode} \"%\" " +
            "</if>" +
            "<if test=\"param.contactName != null and param.contactName != ''\">" +
            "  AND ts.store_contact_name LIKE  \"%\" #{param.contactName} \"%\" " +
            "</if>" +
            "<if test=\"param.contactPhone != null and param.contactPhone != ''\">" +
            "  AND ts.store_contact_phone LIKE  \"%\" #{param.contactPhone} \"%\" " +
            "</if>" +
            "<if test=\"param.deliveryName != null and param.deliveryName != ''\">" +
            " AND ts.delivery_name LIKE  \"%\" #{param.deliveryName} \"%\" " +
            "</if>" +
            "<if test=\"param.deliveryPhone != null and param.deliveryPhone != ''\">" +
            " AND ts.delivery_phone LIKE  \"%\" #{param.deliveryPhone} \"%\" " +
            "</if>" +
            "<if test=\"param.cityCode != null and param.cityCode != ''\">" +
            "  AND ts.city_code = #{param.cityCode}" +
            "</if>" +
            "<if test=\"param.status != null and param.status != 0\">" +
            "  AND ts.status = #{param.status}" +
            "</if>" +
            "ORDER BY ts.create_time DESC" +
            "</script>"
    )
    Integer count(@Param("param") TallySheetQueryDto param);

    @Select("<script>" +
            "SELECT DISTINCT ts.*," +
            " mi.login_account" +
            " FROM tally_sheet ts" +
            " LEFT JOIN tally_sheet_goods tsg ON ts.tally_sheet_code = tsg.tall_sheet_code" +
            " LEFT JOIN merchant_info mi ON ts.merchant_info_code = mi.merchant_info_code" +
            " WHERE tally_sheet_id = #{tallySheetId}" +
            "</script>"
    )
    TallySheetWithGoodsInfoDto detail(@Param("tallySheetId") Integer tallySheetId);

    @Select("<script>" +
            "SELECT DISTINCT ts.*," +
            " mi.login_account" +
            " FROM tally_sheet ts" +
            " LEFT JOIN tally_sheet_goods tsg ON ts.tally_sheet_code = tsg.tall_sheet_code" +
            " LEFT JOIN merchant_info mi ON ts.merchant_info_code = mi.merchant_info_code" +
            " WHERE tally_sheet_code = #{tallySheetCode}" +
            "</script>"
    )
    TallySheetWithGoodsInfoDto detailByCode(@Param("tallySheetCode") String tallySheetCode);
}
