package me.zhengjie.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import me.zhengjie.db.dao.AreaGoodsInfoDao;
import me.zhengjie.db.entity.AreaGoodsInfoEntity;
import me.zhengjie.db.mapper.AreaGoodsInfoMapper;
import org.springframework.stereotype.Service;

/**
 * 商品信息表(AreaGoodsInfo)表服务实现类
 *
 * @author surjur
 * @since 2021-12-13 10:44:44
 */
@Service
public class AreaGoodsInfoDaoImpl extends ServiceImpl<AreaGoodsInfoMapper, AreaGoodsInfoEntity> implements AreaGoodsInfoDao {

}
