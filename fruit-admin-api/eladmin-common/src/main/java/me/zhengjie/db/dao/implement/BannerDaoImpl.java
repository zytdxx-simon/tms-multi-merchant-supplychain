package me.zhengjie.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import me.zhengjie.db.dao.BannerDao;
import me.zhengjie.db.entity.BannerEntity;
import me.zhengjie.db.mapper.BannerMapper;
import org.springframework.stereotype.Service;

/**
 * banner表(Banner)表服务实现类
 *
 * @author surjur
 * @since 2022-03-21 16:35:09
 */
@Service
public class BannerDaoImpl extends ServiceImpl<BannerMapper, BannerEntity> implements BannerDao {

}
