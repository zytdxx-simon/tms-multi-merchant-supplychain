package com.baqiandou.fruit.common.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baqiandou.fruit.common.db.dao.UserInfoDao;
import com.baqiandou.fruit.common.db.dao.mapper.UserInfoMapper;
import com.baqiandou.fruit.common.db.entity.UserInfoEntity;
import org.springframework.stereotype.Service;

/**
 * 用户基表(UserInfo)表服务实现类
 *
 * @author surjur
 * @since 2021-11-17 10:26:36
 */
@Service
public class UserInfoDaoImpl extends ServiceImpl<UserInfoMapper, UserInfoEntity> implements UserInfoDao {

}
