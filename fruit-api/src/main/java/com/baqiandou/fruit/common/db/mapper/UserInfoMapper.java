package com.baqiandou.fruit.common.db.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baqiandou.fruit.common.db.entity.UserInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 用户基表(UserInfo)表数据库访问层
 *
 * @author surjur
 * @since 2021-11-17 10:26:36
 */
@Repository
@Mapper
public interface UserInfoMapper extends BaseMapper<UserInfoEntity> {

}
