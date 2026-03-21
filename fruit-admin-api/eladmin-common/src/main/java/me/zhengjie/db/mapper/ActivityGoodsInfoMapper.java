package me.zhengjie.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import me.zhengjie.db.dto.ActivityGoodsInfoQueryDto;
import me.zhengjie.db.dto.ActivityWithGoodsInfoDto;
import me.zhengjie.db.dto.DetailWithGoodsInfoDto;
import me.zhengjie.db.dto.GoodsSearchDto;
import me.zhengjie.db.entity.ActivityGoodsInfoEntity;
import me.zhengjie.db.entity.GoodsInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;


/**
 * 活动商品信息表(ActivityGoodsInfo)表数据库访问层
 *
 * @author surjur
 * @since 2021-12-13 10:44:24
 */
@Repository
@Mapper
public interface ActivityGoodsInfoMapper extends BaseMapper<ActivityGoodsInfoEntity> {

    @Select("<script>" +
            "SELECT gi.goods_info_code," +
            " agi.activity_goods_info_id," +
            " agi.city_code," +
            " gi.goods_info_id," +
            " gi.goods_name," +
            " gi.goods_img," +
            " gi.forecast_weight," +
            " agi.sale_price," +
            " (agi.sale_price * gi.forecast_weight) as forecast_price," +
            " gi.price_unit," +
            " agi.price_label," +
            " gi.corner_mark," +
            " gi.tag," +
            " agi.stock," +
            " agi.actual_sales," +
            " agi.sales," +
            " agi.start_time," +
            " agi.end_time," +
            " agi.status," +
            " agi.weight," +
            " agi.create_time" +
            " FROM activity_goods_info agi" +
            " LEFT JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code" +
            " WHERE agi.is_delete = 0" +
            " AND gi.is_delete = 0" +
            "<if test=\"param.cityCode != null and param.cityCode != ''\">" +
            " AND agi.city_code = #{param.cityCode} " +
            "</if>" +
            "<if test=\"param.goodsInfoCode != null and param.goodsInfoCode != ''\">" +
            " AND gi.goods_info_code like \"%\" #{param.goodsInfoCode} \"%\" " +
            "</if>" +
            "<if test=\"param.goodsName != null and param.goodsName != ''\">" +
            " AND gi.goods_name like \"%\" #{param.goodsName} \"%\" " +
            "</if>" +
            "<if test=\"param.status != null and param.status != 0\">" +
            " AND agi.status = #{param.status} " +
            "</if>" +
            "<if test=\"param.categoryId != null and param.categoryId != 0\">" +
            " AND gi.category_id = #{param.categoryId} " +
            "</if>" +
            "<if test=\"param.indexCategoryId != null and param.indexCategoryId != 0\">" +
            " AND gi.index_category_id = #{param.indexCategoryId} " +
            "</if>" +
            "<if test=\"param.isRecommendShoppingCart != null \">" +
            " AND gi.is_recommend_shopping_cart = #{param.isRecommendShoppingCart} " +
            "</if>" +
            "<if test=\"param.createTimeStart != null and param.createTimeEnd != null\">" +
            " AND agi.create_time between #{param.createTimeStart} and #{param.createTimeEnd}" +
            "</if>" +
            "<if test=\"param.forecastPriceStart != null \">" +
            " AND agi.sale_price * gi.forecast_weight &gt;= #{param.forecastPriceStart}" +
            "</if>" +
            "<if test=\"param.forecastPriceEnd != null \">" +
            " AND agi.sale_price * gi.forecast_weight &lt;= #{param.forecastPriceEnd}" +
            "</if>" +
            "<if test=\"param.actualSalesStart != null \">" +
            " AND agi.actual_sales &gt;= #{param.actualSalesStart}" +
            "</if>" +
            "<if test=\"param.actualSalesEnd != null \">" +
            " AND agi.actual_sales &lt;= #{param.actualSalesEnd}" +
            "</if>" +
            "<if test=\"param.salePriceStart != null \">" +
            " AND agi.sale_price &gt;= #{param.salePriceStart}" +
            "</if>" +
            "<if test=\"param.salePriceEnd != null \">" +
            " AND agi.sale_price &lt;= #{param.salePriceEnd}" +
            "</if>" +
            " ORDER BY agi.create_time DESC" +
            "</script>")
    Page<ActivityWithGoodsInfoDto> activityGoodsList(@Param("page") Page<GoodsInfoEntity> page, @Param("param") ActivityGoodsInfoQueryDto param);

    @Select("<script>" +
            "SELECT  COUNT(agi.activity_goods_info_code)" +
            " FROM activity_goods_info agi" +
            " LEFT JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code" +
            " WHERE agi.is_delete = 0" +
            " AND gi.is_delete = 0" +
            "<if test=\"param.cityCode != null and param.cityCode != ''\">" +
            " AND agi.city_code = #{param.cityCode} " +
            "</if>" +
            "<if test=\"param.goodsInfoCode != null and param.goodsInfoCode != ''\">" +
            " AND gi.goods_info_code like \"%\" #{param.goodsInfoCode} \"%\" " +
            "</if>" +
            "<if test=\"param.goodsName != null and param.goodsName != ''\">" +
            " AND gi.goods_name like \"%\" #{param.goodsName} \"%\" " +
            "</if>" +
            "<if test=\"param.status != null and param.status != 0\">" +
            " AND agi.status = #{param.status} " +
            "</if>" +
            "<if test=\"param.categoryId != null and param.categoryId != 0\">" +
            " AND gi.category_id = #{param.categoryId} " +
            "</if>" +
            "<if test=\"param.indexCategoryId != null and param.indexCategoryId != 0\">" +
            " AND gi.index_category_id = #{param.indexCategoryId} " +
            "</if>" +
            "<if test=\"param.isRecommendShoppingCart != null \">" +
            " AND gi.is_recommend_shopping_cart = #{param.isRecommendShoppingCart} " +
            "</if>" +
            "<if test=\"param.createTimeStart != null and param.createTimeEnd != null\">" +
            " AND agi.create_time between #{param.createTimeStart} and #{param.createTimeEnd}" +
            "</if>" +
            "<if test=\"param.forecastPriceStart != null \">" +
            " AND agi.sale_price * gi.forecast_weight &gt;= #{param.forecastPriceStart}" +
            "</if>" +
            "<if test=\"param.forecastPriceEnd != null \">" +
            " AND agi.sale_price * gi.forecast_weight &lt;= #{param.forecastPriceEnd}" +
            "</if>" +
            "<if test=\"param.actualSalesStart != null \">" +
            " AND agi.actual_sales &gt;= #{param.actualSalesStart}" +
            "</if>" +
            "<if test=\"param.actualSalesEnd != null \">" +
            " AND agi.actual_sales &lt;= #{param.actualSalesEnd}" +
            "</if>" +
            " ORDER BY agi.create_time DESC" +
            "</script>")
    Integer countActivityGoods(@Param("param") ActivityGoodsInfoQueryDto param);

    /**
     * 理货单增加商品时候搜索商品列表
     * @param keywords
     * @return
     */
    @Select("<script>" +
            "SELECT DISTINCT agi.activity_goods_info_code AS goods_info_code," +
            " city_code," +
            " activity_goods_info_id AS goods_info_id," +
            " CONCAT(gi.goods_name, ' ', agi.sale_price, '元/', gi.price_unit) AS goods_info_name" +
            " FROM activity_goods_info agi" +
            " LEFT JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code" +
            " WHERE gi.goods_info_code LIKE \"%\" #{keywords} \"%\"" +
            " OR gi.goods_name LIKE \"%\" #{keywords} \"%\" " +
            "</script>")
    List<GoodsSearchDto> tallySheetGoodsSearch(@Param("keywords") String keywords);

    /**
     * 理货单增加商品时候查询商品详情
     * @param goodsInfoCode
     * @return
     */
    @Select("<script>" +
            "SELECT agi.activity_goods_info_code AS goods_info_code," +
            " gi.sale_price," +
            " gi.goods_name as goods_info_name," +
            " gi.forecast_weight," +
            " gi.sell_unit" +
            " FROM activity_goods_info agi" +
            " LEFT JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code" +
            " WHERE agi.area_goods_info_code = #{goodsInfoCode}" +
            "</script>")
    DetailWithGoodsInfoDto detailWithGoodsInfoDto(@Param("goodsInfoCode") String goodsInfoCode);
}
