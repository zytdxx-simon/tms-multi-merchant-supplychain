package com.baqiandou.fruit.common.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baqiandou.fruit.common.db.entity.TallySheetGoodsEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 收货单商品表(TallySheetGoods)表数据库访问层
 *
 * @author surjur
 * @since 2021-11-30 15:12:27
 */
@Repository
@Mapper
public interface TallySheetGoodsMapper extends BaseMapper<TallySheetGoodsEntity> {

}
