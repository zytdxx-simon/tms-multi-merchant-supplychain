package me.zhengjie.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.zhengjie.db.entity.TallySheetGoodsEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;

/**
 * 收货单商品表(TallySheetGoods)表数据库访问层
 *
 * @author surjur
 * @since 2021-12-13 13:49:54
 */
@Repository
@Mapper
public interface TallySheetGoodsMapper extends BaseMapper<TallySheetGoodsEntity> {

    /*@Select("<script>" +
            "SELECT ANY_VALUE(a.goods_name) AS goods_name," +
            " ANY_VALUE(a.specification) AS specification," +
            " ANY_VALUE(a.sale_price) AS sale_price," +
            " ANY_VALUE(a.price_unit) AS price_unit," +
            " ANY_VALUE(a.goods_temp_code) AS goodsTempCode," +
            " ANY_VALUE(b.supplier_code) AS goodsSupplierCode," +
            " ANY_VALUE(b.service_fee) AS goodsServiceFee," +
            " ANY_VALUE(c.supplier_name) AS supplierName, " +
            " SUM(a.goods_num) AS goods_num," +
            " SUM(a.goods_num * a.forecast_weight) AS forecast_weight" +
            " FROM tally_sheet_goods a " +
            " left join goods_info b  on a.goods_temp_code=b.goods_info_code" +
            " left join supplier_info c on c.supplier_code= b.supplier_code " +
            " WHERE a.create_time>= " +
            " LIKE \"%\" #{exportTime} \"%\" " +
            " AND a.goods_num > 0" +
            " GROUP BY b.supplier_code" +
            "</script>"
    )
    List<TallySheetGoodsEntity> purchaseOrder(@Param("exportTime") String exportTime);*/


    @Select("<script>" +
            "SELECT ANY_VALUE(a.goods_name) AS goods_name," +
            " ANY_VALUE(a.specification) AS specification," +
            " ANY_VALUE(a.sale_price) AS sale_price," +
            " ANY_VALUE(a.price_unit) AS price_unit," +
            " ANY_VALUE(a.goods_temp_code) AS goodsTempCode," +
            " ANY_VALUE(b.supplier_code) AS goodsSupplierCode," +
            " ANY_VALUE(b.service_fee) AS goodsServiceFee," +
            " ANY_VALUE(c.supplier_name) AS supplierName, " +
            " SUM(a.goods_num) AS goods_num," +
            " SUM(a.goods_num * a.forecast_weight) AS forecast_weight" +
            " FROM tally_sheet_goods a " +
            " left join goods_info b  on a.goods_temp_code=b.goods_info_code" +
            " left join supplier_info c on c.supplier_code= b.supplier_code " +
            " WHERE a.create_time &gt;=#{startTime} and a.create_time &lt; #{endTime}" +
            " AND a.goods_num > 0" +
            " GROUP BY a.goods_temp_code" +
            " order by b.supplier_code" +
            "</script>"
    )
    List<TallySheetGoodsEntity> purchaseOrder(@Param("startTime") String startTime, @Param("endTime") String endTime);


    @Select("<script>" +
            "SELECT ANY_VALUE(a.goods_name) AS goods_name," +
            " ANY_VALUE(a.specification) AS specification," +
            " ANY_VALUE(a.sale_price) AS sale_price," +
            " ANY_VALUE(a.price_unit) AS price_unit," +
            " ANY_VALUE(a.goods_temp_code) AS goodsTempCode," +
            " ANY_VALUE(s.deliver_memo) AS deliverMemo, " +
            " ANY_VALUE(s.store_name) AS storeName, " +
            " SUM(a.goods_num) AS goods_num," +
            " SUM(a.goods_num * a.forecast_weight) AS forecast_weight" +
            " FROM tally_sheet_goods a " +
            " left join store_info s on s.store_info_code= a.store_info_code " +
            " WHERE a.create_time &gt;=#{startTime} and a.create_time &lt; #{endTime}" +
            " AND a.goods_num > 0" +
            " AND s.deliver_memo like #{deliverMemo}" +
            " GROUP BY a.goods_temp_code" +
            " order by s.deliver_memo" +
            "</script>"
    )
    List<HashMap<String,Object>> purchaseOrderBydeliverMemo(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("deliverMemo") String deliverMemo);

    @Select("<script>" +
            "SELECT a.goods_name AS goods_name, " +
            "a.specification as specification, " +
            "a.sale_price AS sale_price, " +
            "a.goods_num  AS goods_num, " +
            "a.price_unit AS price_unit, " +
            "c.supplier_name as supplier_name, " +
            "a.goods_temp_code AS goodsTempCode, " +
            "s.contact_phone as contactPhone, " +
            "s.contact_name as contactName, " +
            "s.store_name  AS storeName, " +
            "s.deliver_memo AS deliverMemo, " +
            "b.service_fee  AS goodsServiceFee, " +
            "a.create_time  " +
            "FROM tally_sheet_goods a " +
            "left join store_info s on s.store_info_code = a.store_info_code  " +
            "left join goods_info b  on a.goods_temp_code = b.goods_info_code  " +
            "left join supplier_info c on c.supplier_code = b.supplier_code  " +
            "WHERE a.create_time &gt;=#{startTime} and a.create_time &lt;=#{endTime}  " +
            "AND a.goods_num > 0  " +
            "and c.supplier_code =#{supplierCodeInfo}  " +
            "order by s.store_name" +
            "</script>"
    )
    List<HashMap<String,Object>> exportSupplierSheet(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("supplierCodeInfo") String supplierCodeInfo);

    @Select("<script>" +
            "SELECT a.goods_name AS goods_name, " +
            "a.specification as specification, " +
            "a.sale_price AS sale_price, " +
            "a.goods_num  AS goods_num, " +
            "a.price_unit AS price_unit, " +
            "c.supplier_name as supplier_name, " +
            "a.goods_temp_code AS goodsTempCode, " +
            "s.contact_phone as contactPhone, " +
            "s.contact_name as contactName, " +
            "s.store_name  AS storeName, " +
            "s.deliver_memo AS deliverMemo, " +
            "CONCAT(IFNULL(s.province,''),IFNULL(s.city,''),IFNULL(s.region,''),IFNULL(s.address,'')) as shopAddress, " +
            "b.service_fee  AS goodsServiceFee, " +
            "a.create_time  " +
            "FROM tally_sheet_goods a " +
            "left join store_info s on s.store_info_code = a.store_info_code  " +
            "left join goods_info b  on a.goods_temp_code = b.goods_info_code  " +
            "left join supplier_info c on c.supplier_code = b.supplier_code  " +
            "WHERE a.create_time &gt;=#{startTime} and a.create_time &lt;=#{endTime}  " +
            "AND a.goods_num > 0  " +
            "<if test=\"storeInfoCode != null and storeInfoCode != ''\">" +
            " and s.store_info_code =#{storeInfoCode}  " +
            "</if>" +
            "<if test=\"deliverMemo != null and deliverMemo != ''\">" +
            " AND s.deliver_memo like #{deliverMemo}" +
            "</if>" +
            "order by s.store_name" +
            "</script>"
    )
    List<HashMap<String,Object>> exportShopSheet(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("storeInfoCode") String storeInfoCode, @Param("deliverMemo") String deliverMemo);

    @Select("<script>" +
            "select " +
            "    a.tall_sheet_code as tall_sheet_code, " +
            "    b.tally_sheet_id as tally_sheet_id, " +
            " a.goods_name as goods_name," +
            " a.specification as specification," +
            " a.sale_price as sale_price," +
            " a.price_unit as price_unit," +
            " a.goods_temp_code as goodsTempCode," +
            " s.deliver_memo as deliverMemo," +
            " s.store_name as storeName " +
            " from tally_sheet_goods a" +
            " left join tally_sheet b on" +
            " b.tally_sheet_code = a.tall_sheet_code" +
            " left join store_info s on" +
            " s.store_info_code = a.store_info_code" +
            " WHERE a.create_time &gt;=#{startTime} and a.create_time &lt; #{endTime}" +
            " AND a.goods_num > 0" +
            " AND s.deliver_memo like #{deliverMemo}" +
            " order by s.deliver_memo" +
            "</script>"
    )
    List<HashMap<String,Object>> getTallySheetIds(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("deliverMemo") String deliverMemo);

    /**
     * 计算整个理货单商品总计
     * @return
     */
    @Select("<script>" +
            "SELECT SUM(goods_num)" +
            "FROM tally_sheet_goods" +
            " WHERE tall_sheet_code = #{tallySheetCode}" +
            "</script>"
    )
    Integer countTallySheetGoodsAllCount(@Param("tallySheetCode") String tallySheetCode);
}
