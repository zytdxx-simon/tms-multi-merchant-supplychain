package me.zhengjie.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import me.zhengjie.db.dao.UserInfoDao;
import me.zhengjie.db.dao.mapper.UserInfoMapper;
import me.zhengjie.db.entity.UserInfoEntity;
import org.springframework.stereotype.Service;

/**
 * 用户基表(UserInfo)表服务实现类
 *
 * @author wuping
 * @since 2022-03-02 21:47:12
 */
@Service
public class UserInfoDaoImpl extends ServiceImpl<UserInfoMapper, UserInfoEntity> implements UserInfoDao {

}
