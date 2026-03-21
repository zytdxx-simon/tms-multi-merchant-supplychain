package com.baqiandou.fruit.common.db.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baqiandou.fruit.common.db.entity.StoreInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 门店表(StoreInfo)表数据库访问层
 *
 * @author surjur
 * @since 2021-11-17 10:26:28
 */
@Repository
@Mapper
public interface StoreInfoMapper extends BaseMapper<StoreInfoEntity> {

}
