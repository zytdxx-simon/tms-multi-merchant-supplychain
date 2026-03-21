package com.baqiandou.fruit.common.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baqiandou.fruit.common.db.dao.DriverInfoDao;
import com.baqiandou.fruit.common.db.entity.DriverInfoEntity;
import com.baqiandou.fruit.common.db.mapper.DriverInfoMapper;
import org.springframework.stereotype.Service;

/**
 * 商户表(DriverInfo)表服务实现类
 *
 * @author surjur
 * @since 2022-03-10 11:17:29
 */
@Service
public class DriverInfoDaoImpl extends ServiceImpl<DriverInfoMapper, DriverInfoEntity> implements DriverInfoDao {

}
