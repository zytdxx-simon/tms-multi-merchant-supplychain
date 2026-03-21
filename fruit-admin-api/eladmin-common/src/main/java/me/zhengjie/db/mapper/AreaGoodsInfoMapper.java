package me.zhengjie.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.zhengjie.db.dto.DetailWithGoodsInfoDto;
import me.zhengjie.db.dto.GoodsSearchDto;
import me.zhengjie.db.entity.AreaGoodsInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 商品信息表(AreaGoodsInfo)表数据库访问层
 *
 * @author surjur
 * @since 2021-12-13 10:44:44
 */
@Repository
@Mapper
public interface AreaGoodsInfoMapper extends BaseMapper<AreaGoodsInfoEntity> {

    /**
     * 理货单增加商品时候搜索商品列表
     * @param keywords
     * @return
     */
    @Select("<script>" +
            "SELECT DISTINCT agi.area_goods_info_code AS goods_info_code," +
            " city_code," +
            " area_goods_info_id AS goods_info_id," +
            " CONCAT(gi.goods_name, ' ', agi.sale_price, '元/', gi.price_unit) AS goods_info_name" +
            " FROM area_goods_info agi" +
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
            "SELECT agi.area_goods_info_code AS goods_info_code," +
            " gi.sale_price," +
            " gi.goods_name as goods_info_name," +
            " gi.forecast_weight," +
            " gi.sell_unit" +
            " FROM area_goods_info agi" +
            " LEFT JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code" +
            " WHERE agi.area_goods_info_code = #{goodsInfoCode}" +
            "</script>")
    DetailWithGoodsInfoDto detailWithGoodsInfoDto(@Param("goodsInfoCode") String goodsInfoCode);

}
