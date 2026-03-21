package com.baqiandou.fruit.common.db.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baqiandou.fruit.common.db.entity.ActivityGoodsInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 活动商品信息表(ActivityGoodsInfo)表数据库访问层
 *
 * @author surjur
 * @since 2021-11-18 13:58:01
 */
@Repository
@Mapper
public interface ActivityGoodsInfoMapper extends BaseMapper<ActivityGoodsInfoEntity> {

}
