package com.baqiandou.fruit.common.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baqiandou.fruit.common.db.dao.StoreInfoDao;
import com.baqiandou.fruit.common.db.dao.mapper.StoreInfoMapper;
import com.baqiandou.fruit.common.db.entity.StoreInfoEntity;
import org.springframework.stereotype.Service;

/**
 * 门店表(StoreInfo)表服务实现类
 *
 * @author surjur
 * @since 2021-11-17 10:26:28
 */
@Service
public class StoreInfoDaoImpl extends ServiceImpl<StoreInfoMapper, StoreInfoEntity> implements StoreInfoDao {

}
