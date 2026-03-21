package com.baqiandou.fruit.common.db.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baqiandou.fruit.common.db.entity.BannerEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * banner表(Banner)表数据库访问层
 *
 * @author surjur
 * @since 2021-11-11 16:07:00
 */
@Repository
@Mapper
public interface BannerMapper extends BaseMapper<BannerEntity> {

}
