package me.zhengjie.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.zhengjie.db.entity.ActivityEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 活动表(Activity)表数据库访问层
 *
 * @author surjur
 * @since 2021-12-17 16:32:22
 */
@Repository
@Mapper
public interface ActivityMapper extends BaseMapper<ActivityEntity> {

}
