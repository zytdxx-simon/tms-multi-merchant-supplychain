package com.baqiandou.fruit.common.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baqiandou.fruit.common.db.dao.GoodsInfoDao;
import com.baqiandou.fruit.common.db.entity.GoodsInfoEntity;
import com.baqiandou.fruit.common.db.mapper.GoodsInfoMapper;
import org.springframework.stereotype.Service;

/**
 * 商品信息表(GoodsInfo)表服务实现类
 *
 * @author surjur
 * @since 2021-11-18 11:21:27
 */
@Service
public class GoodsInfoDaoImpl extends ServiceImpl<GoodsInfoMapper, GoodsInfoEntity> implements GoodsInfoDao {

}
