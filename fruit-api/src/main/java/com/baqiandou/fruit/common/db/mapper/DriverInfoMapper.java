package com.baqiandou.fruit.common.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baqiandou.fruit.common.db.entity.DriverInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 商户表(DriverInfo)表数据库访问层
 *
 * @author surjur
 * @since 2022-03-10 11:17:29
 */
@Repository
@Mapper
public interface DriverInfoMapper extends BaseMapper<DriverInfoEntity> {

}
