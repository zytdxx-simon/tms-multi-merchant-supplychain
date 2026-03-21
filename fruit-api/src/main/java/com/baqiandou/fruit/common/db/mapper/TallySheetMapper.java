package com.baqiandou.fruit.common.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baqiandou.fruit.common.db.entity.TallySheetEntity;
import com.baqiandou.fruit.driver.param.DeliveryNoteListParam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

/**
 * 理货单(后台)/送货单(司机)/收货单(用户)(TallySheet)表数据库访问层
 *
 * @author surjur
 * @since 2021-12-02 19:25:47
 */
@Repository
@Mapper
public interface TallySheetMapper extends BaseMapper<TallySheetEntity> {

    /**
     * 送货单列表
     * @param page
     * @param param
     * @return
     */
    @Select("<script>" +
            "SELECT *" +
            " FROM tally_sheet" +
            " WHERE 1 = 1" +
            " AND delivery_phone = #{param.deliveryPhone}" +
            " AND status not in (3,5)" +
            "<if test=\"param.status != null and param.status != 0\">" +
            "  AND status = #{param.status}" +
            "</if>" +
            "<if test=\"param.deliveryStatus != null and param.deliveryStatus != 0\">" +
            "  AND delivery_status = #{param.deliveryStatus}" +
            "</if>" +
            "<if test=\"param.keyword != null and param.keyword != ''\">" +
            "  AND (store_contact_phone like \"%\" #{param.keyword} \"%\" or store_name like \"%\" #{param.keyword} \"%\" or tally_sheet_code like \"%\" #{param.keyword} \"%\")" +
            "</if>" +
            "<choose>" +
            "    <when test=\"param.status != null and param.status !='' and param.status == 1\">" +
            "       ORDER BY ROUND(6378.138 * 2 * ASIN(SQRT(POW(SIN((#{param.currentLat} * PI() / 180 - delivery_address_lat * PI() / 180) / 2),2) + COS(#{param.currentLat} * PI() / 180) * COS(delivery_address_lat * PI() / 180) * POW(SIN((#{param.currentLon} * PI() / 180 - delivery_address_lon * PI() / 180) / 2),2))) * 1000) ASC" +
            "    </when>" +
            "    <otherwise>" +
            "       ORDER BY create_time DESC" +
            "    </otherwise>" +
            "</choose>" +
            "</script>"
    )
    Page<TallySheetEntity> list(@Param("page") Page<TallySheetEntity> page, @Param("param") DeliveryNoteListParam param);
}
