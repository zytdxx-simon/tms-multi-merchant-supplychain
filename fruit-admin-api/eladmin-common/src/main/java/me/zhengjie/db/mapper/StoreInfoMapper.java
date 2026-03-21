package me.zhengjie.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.zhengjie.db.entity.StoreInfoEntity;
import me.zhengjie.db.entity.TallySheetGoodsEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 门店表(StoreInfo)表数据库访问层
 *
 * @author surjur
 * @since 2021-12-13 15:56:08
 */
@Repository
@Mapper
public interface StoreInfoMapper extends BaseMapper<StoreInfoEntity> {
    @Select("<script>" +
            " select * from store_info s where s.audit_status =2 " +
            " and store_info_code not in ( " +
            " select store_info_code from order_info o where " +
            "  create_time &gt;=#{startTime} and create_time &lt; #{endTime} " +
            "  and status in (2,3,4,5) " +
            ") " +
            "</script>"
    )
    List<StoreInfoEntity> queryCustomerNoOrder(@Param("startTime") String startTime, @Param("endTime") String endTime);

}
