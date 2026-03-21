package me.zhengjie.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import me.zhengjie.db.dao.DriverInfoDao;
import me.zhengjie.db.dao.mapper.DriverInfoMapper;
import me.zhengjie.db.entity.DriverInfoEntity;
import org.springframework.stereotype.Service;

/**
 * 商户表(DriverInfo)表服务实现类
 *
 * @author wuping
 * @since 2022-03-02 22:11:22
 */
@Service
public class DriverInfoDaoImpl extends ServiceImpl<DriverInfoMapper, DriverInfoEntity> implements DriverInfoDao {

}
