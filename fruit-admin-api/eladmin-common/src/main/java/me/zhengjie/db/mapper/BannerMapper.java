package me.zhengjie.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.zhengjie.db.entity.BannerEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * banner表(Banner)表数据库访问层
 *
 * @author surjur
 * @since 2022-03-21 16:35:09
 */
@Repository
@Mapper
public interface BannerMapper extends BaseMapper<BannerEntity> {

}
