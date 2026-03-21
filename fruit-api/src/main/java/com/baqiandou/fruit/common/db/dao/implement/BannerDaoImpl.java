package com.baqiandou.fruit.common.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baqiandou.fruit.common.db.dao.BannerDao;
import com.baqiandou.fruit.common.db.dao.mapper.BannerMapper;
import com.baqiandou.fruit.common.db.entity.BannerEntity;
import org.springframework.stereotype.Service;

/**
 * banner表(Banner)表服务实现类
 *
 * @author surjur
 * @since 2021-11-11 16:07:01
 */
@Service
public class BannerDaoImpl extends ServiceImpl<BannerMapper, BannerEntity> implements BannerDao {

}
