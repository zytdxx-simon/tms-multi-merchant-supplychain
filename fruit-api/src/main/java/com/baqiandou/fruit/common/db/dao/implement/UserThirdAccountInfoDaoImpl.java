package com.baqiandou.fruit.common.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baqiandou.fruit.common.db.dao.UserThirdAccountInfoDao;
import com.baqiandou.fruit.common.db.dao.mapper.UserThirdAccountInfoMapper;
import com.baqiandou.fruit.common.db.entity.UserThirdAccountInfoEntity;
import org.springframework.stereotype.Service;

/**
 * 第三方账户表(UserThirdAccountInfo)表服务实现类
 *
 * @author surjur
 * @since 2021-11-17 10:26:42
 */
@Service
public class UserThirdAccountInfoDaoImpl extends ServiceImpl<UserThirdAccountInfoMapper, UserThirdAccountInfoEntity> implements UserThirdAccountInfoDao {

}
