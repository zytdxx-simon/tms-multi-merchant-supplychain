package me.zhengjie.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import me.zhengjie.db.dao.StoreInfoDao;
import me.zhengjie.db.entity.StoreInfoEntity;
import me.zhengjie.db.mapper.StoreInfoMapper;
import org.springframework.stereotype.Service;

/**
 * 门店表(StoreInfo)表服务实现类
 *
 * @author surjur
 * @since 2021-12-13 15:56:09
 */
@Service
public class StoreInfoDaoImpl extends ServiceImpl<StoreInfoMapper, StoreInfoEntity> implements StoreInfoDao {

}
