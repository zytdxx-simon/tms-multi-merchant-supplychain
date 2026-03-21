package com.baqiandou.fruit.common.db.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baqiandou.fruit.common.db.entity.AreaGoodsInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 商品信息表(AreaGoodsInfo)表数据库访问层
 *
 * @author surjur
 * @since 2021-11-19 14:05:02
 */
@Repository
@Mapper
public interface AreaGoodsInfoMapper extends BaseMapper<AreaGoodsInfoEntity> {

}
