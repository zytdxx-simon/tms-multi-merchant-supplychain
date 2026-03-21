package me.zhengjie.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.zhengjie.db.entity.GoodsInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 商品信息表(GoodsInfo)表数据库访问层
 *
 * @author surjur
 * @since 2021-12-16 17:17:23
 */
@Repository
@Mapper
public interface GoodsInfoMapper extends BaseMapper<GoodsInfoEntity> {

}
