package me.zhengjie.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import me.zhengjie.db.dao.ActivityGoodsInfoDao;
import me.zhengjie.db.entity.ActivityGoodsInfoEntity;
import me.zhengjie.db.mapper.ActivityGoodsInfoMapper;
import org.springframework.stereotype.Service;

/**
 * 活动商品信息表(ActivityGoodsInfo)表服务实现类
 *
 * @author surjur
 * @since 2021-12-13 10:44:24
 */
@Service
public class ActivityGoodsInfoDaoImpl extends ServiceImpl<ActivityGoodsInfoMapper, ActivityGoodsInfoEntity> implements ActivityGoodsInfoDao {

}
