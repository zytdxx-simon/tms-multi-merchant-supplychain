package me.zhengjie.db.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.zhengjie.db.entity.DriverInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 商户表(DriverInfo)表数据库访问层
 *
 * @author wuping
 * @since 2022-03-02 22:11:22
 */
@Repository
@Mapper
public interface DriverInfoMapper extends BaseMapper<DriverInfoEntity> {

}
