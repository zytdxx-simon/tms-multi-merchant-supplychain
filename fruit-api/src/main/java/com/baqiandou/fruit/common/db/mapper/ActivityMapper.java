package com.baqiandou.fruit.common.db.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baqiandou.fruit.common.db.entity.ActivityEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 活动表(Activity)表数据库访问层
 *
 * @author surjur
 * @since 2021-11-19 14:17:31
 */
@Repository
@Mapper
public interface ActivityMapper extends BaseMapper<ActivityEntity> {

}
