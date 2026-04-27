package com.baqiandou.fruit.common.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baqiandou.fruit.common.db.entity.GoodsInfoEntity;
import com.baqiandou.fruit.goods.dto.*;
import com.baqiandou.fruit.goods.param.ActivityGoodsListParam;
import com.baqiandou.fruit.goods.param.GoodsListParam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 商品信息表(GoodsInfo)表数据库访问层
 *
 * @author surjur
 * @since 2021-11-18 11:21:26
 */
@Repository
@Mapper
public interface GoodsInfoMapper extends BaseMapper<GoodsInfoEntity> {

    /**
     * 登录并且审核过的情况下商品列表
     * @param page
     * @param goodsListParam
     * @return
     */
    @Select("<script>" +
            "SELECT agi.area_goods_info_code as goods_info_code," +
            " gi.goods_name," +
            " gi.goods_img," +
            " agi.sale_price," +
            " gi.price_unit," +
            " agi.price_label," +
            " gi.corner_mark," +
            " gi.tag," +
            " agi.stock," +
            " gi.specification" +
            " FROM area_goods_info agi" +
            " LEFT JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code" +
            " WHERE agi.status = 1" +
            " AND gi.status = 1" +
            " AND agi.is_delete = 0" +
            " AND gi.is_delete = 0" +
            "<if test=\"param.cityCode != null and param.cityCode != ''\">" +
            " AND agi.city_code = #{param.cityCode}" +
            "</if>" +
            "<choose>" +
            " <when test=\"param.isIndex != null and param.isIndex != 0\">" +
            " AND gi.index_category_id = #{param.categoryId}" +
            "</when>" +
            "<otherwise>" +
            "<if test=\"param.categoryId != null and param.categoryId != 0\">" +
            " AND gi.category_id = #{param.categoryId}" +
            "</if>" +
            "</otherwise>" +
            "</choose>" +
            "<if test=\"param.isShoppingCart != null and param.isShoppingCart != 0\">" +
            " AND gi.is_recommend_shopping_cart = 1" +
            "</if>" +
            "<if test=\"param.keywords != null and param.keywords != ''\">" +
            " AND gi.goods_name like \"%\" #{param.keywords} \"%\" " +
            "</if>" +
            "<if test=\"param.sortType == 1\">" +
            " ORDER BY gi.weight ASC, agi.create_time DESC" +
            "</if>" +
            "<if test=\"param.sortType == 2\">" +
            " ORDER BY agi.sales DESC" +
            "</if>" +
            "<if test=\"param.sortType == 3\">" +
            " ORDER BY agi.sale_price ASC" +
            "</if>" +
            "<if test=\"param.sortType == 4\">" +
            " ORDER BY agi.sale_price DESC" +
            "</if>" +
            "</script>")
    Page<GoodsInfoListDTO> list(@Param("page") Page<GoodsInfoEntity> page, @Param("param") GoodsListParam param);


    /**
     * 首页热门推荐商品列表（只要商品勾选了首页即可展示，不强依赖area_goods_info）
     * @param page
     * @param param
     * @return
     */
    @Select("<script>" +
            "SELECT COALESCE(agi.area_goods_info_code, gi.goods_info_code) as goods_info_code," +
            " gi.goods_name," +
            " gi.goods_img," +
            " agi.sale_price," +
            " gi.price_unit," +
            " agi.price_label," +
            " gi.corner_mark," +
            " gi.tag," +
            " agi.stock," +
            " gi.specification" +
            " FROM goods_info gi" +
            " LEFT JOIN area_goods_info agi ON gi.goods_info_code = agi.goods_info_code" +
            "<if test=\"param.cityCode != null and param.cityCode != ''\">"+
            " AND agi.city_code = #{param.cityCode}" +
            "</if>" +
            " WHERE gi.status = 1" +
            " AND gi.is_delete = 0" +
            " AND gi.index_category_id = #{param.categoryId}" +
            " ORDER BY gi.weight ASC, gi.create_time DESC" +
            "</script>")
    Page<GoodsInfoListDTO> indexList(@Param("page") Page<GoodsInfoEntity> page, @Param("param") GoodsListParam param);


    /**
     * 登录并且审核过的情况下活动商品列表
     * @param page
     * @param param
     * @return
     */
    @Select("<script>" +
            "SELECT agi.activity_goods_info_code as goods_info_code," +
            " gi.goods_name," +
            " gi.goods_img," +
            " agi.sale_price," +
            " gi.price_unit," +
            " agi.price_label," +
            " gi.corner_mark," +
            " gi.tag," +
            " agi.stock," +
            " agi.start_time," +
            " agi.end_time," +
            " gi.specification" +
            " FROM activity_goods_info agi" +
            " LEFT JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code" +
            " WHERE agi.status = 1" +
            " AND gi.status = 1" +
            " AND agi.is_delete = 0" +
            " AND gi.is_delete = 0" +
            "<if test=\"param.cityCode != null and param.cityCode != ''\">" +
            " AND agi.city_code = #{param.cityCode}" +
            "</if>" +
            " AND agi.start_time &lt; now()" +
            " AND agi.end_time &gt; now()" +
            " AND agi.activity_id = #{param.activityId}" +
            " ORDER BY agi.weight ASC, agi.create_time DESC" +
            "</script>")
    Page<GoodsInfoListDTO> activityGoodsList(@Param("page") Page<GoodsInfoEntity> page, @Param("param") ActivityGoodsListParam param);

    /**
     * 区域商品详情
     * @param areaGoodsInfoCode
     * @return
     */
    @Select("<script>" +
            "SELECT agi.area_goods_info_code as goods_info_code," +
            " gi.goods_name," +
            " gi.goods_img," +
            " gi.goods_detail," +
            " gi.purchase_specification," +
            " gi.goods_detail_imgs," +
            " agi.sale_price," +
            " gi.price_unit," +
            " agi.price_label," +
            " gi.corner_mark," +
            " gi.specification," +
            " gi.attribute," +
            " gi.tag," +
            " agi.stock," +
            " agi.sales" +
            " FROM area_goods_info agi" +
            " LEFT JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code" +
            " WHERE agi.area_goods_info_code = #{areaGoodsInfoCode}" +
            "<if test=\"cityCode != null and cityCode != ''\">" +
            " AND agi.city_code = #{cityCode}" +
            "</if>" +
//            " AND agi.status = 1" +
//            " AND gi.status = 1" +
//            " AND agi.is_delete = 0" +
//            " AND gi.is_delete = 0" +
            "</script>")
    AreaGoodsInfoDetailDTO detail(@Param("areaGoodsInfoCode") String areaGoodsInfoCode, @Param("cityCode") String cityCode);

    /**
     * 活动商品详情
     * @param activityGoodsInfoCode
     * @return
     */
    @Select("<script>" +
            "SELECT agi.activity_goods_info_code as goods_info_code," +
            " gi.goods_name," +
            " gi.goods_img," +
            " gi.goods_detail," +
            " gi.purchase_specification," +
            " agi.start_time," +
            " agi.end_time," +
            " gi.goods_detail_imgs," +
            " agi.sale_price," +
            " gi.price_unit," +
            " agi.price_label," +
            " gi.corner_mark," +
            " gi.specification," +
            " gi.attribute," +
            " gi.tag," +
            " agi.stock," +
            " agi.sales" +
            " FROM activity_goods_info agi" +
            " LEFT JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code" +
            " WHERE agi.activity_goods_info_code = #{activityGoodsInfoCode}" +
            "<if test=\"cityCode != null and cityCode != ''\">" +
            " AND agi.city_code = #{cityCode}" +
            "</if>" +
//            " AND agi.status = 1" +
//            " AND gi.status = 1" +
//            " AND agi.is_delete = 0" +
//            " AND gi.is_delete = 0" +
//            " AND agi.start_time &lt; now()" +
//            " AND agi.end_time &gt; now()" +
            "</script>")
    ActivityGoodsInfoDetailDTO activityGoodsDetail(@Param("activityGoodsInfoCode") String activityGoodsInfoCode, @Param("cityCode") String cityCode);

    /**
     * 购物车区域商品
     * @param goodsCodeList
     * @param cityCode
     * @return
     */
    @Select("<script>" +
            " SELECT agi.area_goods_info_code AS goods_info_code," +
            " gi.goods_name," +
            " gi.goods_img," +
            " agi.sale_price," +
            " gi.forecast_weight," +
            " gi.price_unit," +
            " gi.sell_unit," +
            " agi.price_label," +
            " gi.specification," +
            " agi.status," +
            " agi.stock," +
            " agi.is_delete" +
            " FROM area_goods_info agi" +
            " LEFT JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code" +
            " WHERE area_goods_info_code IN" +
            "   <foreach collection='goodsCodeList' item='goodsCode' open='(' separator=',' close=')'>" +
            "       #{goodsCode}" +
            "   </foreach>" +
            " AND city_code = #{cityCode}" +
            "</script>")
    List<ShoppingCartRefreshAreaGoodsDTO> shoppingCartAreaGoodsList(@Param("goodsCodeList") List<String> goodsCodeList, @Param("cityCode") String cityCode);

    /**
     * 购物车活动商品
     * @param goodsCodeList
     * @param cityCode
     * @return
     */
    @Select("<script>" +
            " SELECT agi.activity_goods_info_code AS goods_info_code," +
            " gi.goods_name," +
            " gi.goods_img," +
            " agi.sale_price," +
            " gi.sale_price as original_sale_price," +
            " gi.forecast_weight," +
            " gi.price_unit," +
            " gi.sell_unit," +
            " agi.price_label," +
            " gi.specification," +
            " agi.start_time," +
            " agi.end_time," +
            " agi.status," +
            " agi.stock," +
            " agi.is_delete" +
            " FROM activity_goods_info agi" +
            " LEFT JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code" +
            " WHERE activity_goods_info_code IN" +
            "   <foreach collection='goodsCodeList' item='goodsCode' open='(' separator=',' close=')'>" +
            "       #{goodsCode}" +
            "   </foreach>" +
            " AND city_code = #{cityCode}" +
            "</script>")
    List<ShoppingCartRefreshActivityGoodsDTO> shoppingCartActivityGoodsList(@Param("goodsCodeList") List<String> goodsCodeList, @Param("cityCode") String cityCode);
}
