package com.baqiandou.fruit.common.db.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baqiandou.fruit.common.db.entity.UserThirdAccountInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 第三方账户表(UserThirdAccountInfo)表数据库访问层
 *
 * @author surjur
 * @since 2021-11-17 10:26:42
 */
@Repository
@Mapper
public interface UserThirdAccountInfoMapper extends BaseMapper<UserThirdAccountInfoEntity> {

}
