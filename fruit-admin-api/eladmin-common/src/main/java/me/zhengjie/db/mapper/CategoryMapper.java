package me.zhengjie.db.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.zhengjie.db.entity.CategoryEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 分类表(Category)表数据库访问层
 *
 * @author wuping
 * @since 2022-02-04 13:10:24
 */
@Repository
@Mapper
public interface CategoryMapper extends BaseMapper<CategoryEntity> {

}
