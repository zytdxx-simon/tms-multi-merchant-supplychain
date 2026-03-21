package me.zhengjie.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import me.zhengjie.db.dao.ActivityDao;
import me.zhengjie.db.entity.ActivityEntity;
import me.zhengjie.db.mapper.ActivityMapper;
import org.springframework.stereotype.Service;

/**
 * 活动表(Activity)表服务实现类
 *
 * @author surjur
 * @since 2021-12-17 16:32:22
 */
@Service
public class ActivityDaoImpl extends ServiceImpl<ActivityMapper, ActivityEntity> implements ActivityDao {

}
