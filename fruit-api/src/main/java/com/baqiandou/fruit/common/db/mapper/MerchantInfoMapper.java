package com.baqiandou.fruit.common.db.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baqiandou.fruit.common.db.entity.MerchantInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 商户表(MerchantInfo)表数据库访问层
 *
 * @author surjur
 * @since 2021-11-17 10:25:56
 */
@Repository
@Mapper
public interface MerchantInfoMapper extends BaseMapper<MerchantInfoEntity> {

}
