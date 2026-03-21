package com.baqiandou.fruit.common.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baqiandou.fruit.common.db.dao.MerchantInfoDao;
import com.baqiandou.fruit.common.db.dao.mapper.MerchantInfoMapper;
import com.baqiandou.fruit.common.db.entity.MerchantInfoEntity;
import org.springframework.stereotype.Service;

/**
 * 商户表(MerchantInfo)表服务实现类
 *
 * @author surjur
 * @since 2021-11-17 10:25:57
 */
@Service
public class MerchantInfoDaoImpl extends ServiceImpl<MerchantInfoMapper, MerchantInfoEntity> implements MerchantInfoDao {

}
