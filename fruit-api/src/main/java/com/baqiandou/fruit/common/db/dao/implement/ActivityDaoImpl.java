package com.baqiandou.fruit.common.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baqiandou.fruit.common.db.dao.ActivityDao;
import com.baqiandou.fruit.common.db.dao.mapper.ActivityMapper;
import com.baqiandou.fruit.common.db.entity.ActivityEntity;
import org.springframework.stereotype.Service;

/**
 * 活动表(Activity)表服务实现类
 *
 * @author surjur
 * @since 2021-11-19 14:17:31
 */
@Service
public class ActivityDaoImpl extends ServiceImpl<ActivityMapper, ActivityEntity> implements ActivityDao {

}
