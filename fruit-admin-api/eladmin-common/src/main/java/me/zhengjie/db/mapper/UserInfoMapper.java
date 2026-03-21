package me.zhengjie.db.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.zhengjie.db.entity.UserInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 用户基表(UserInfo)表数据库访问层
 *
 * @author wuping
 * @since 2022-03-02 21:47:12
 */
@Repository
@Mapper
public interface UserInfoMapper extends BaseMapper<UserInfoEntity> {

}
