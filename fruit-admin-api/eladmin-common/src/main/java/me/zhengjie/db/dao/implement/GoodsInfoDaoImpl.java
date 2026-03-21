package me.zhengjie.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import me.zhengjie.db.dao.GoodsInfoDao;
import me.zhengjie.db.entity.GoodsInfoEntity;
import me.zhengjie.db.mapper.GoodsInfoMapper;
import org.springframework.stereotype.Service;

/**
 * 商品信息表(GoodsInfo)表服务实现类
 *
 * @author surjur
 * @since 2021-12-16 17:17:23
 */
@Service
public class GoodsInfoDaoImpl extends ServiceImpl<GoodsInfoMapper, GoodsInfoEntity> implements GoodsInfoDao {

}
