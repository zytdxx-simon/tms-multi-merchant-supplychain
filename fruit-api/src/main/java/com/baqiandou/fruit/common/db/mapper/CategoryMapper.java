package com.baqiandou.fruit.common.db.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baqiandou.fruit.common.db.entity.CategoryEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 分类表(Category)表数据库访问层
 *
 * @author surjur
 * @since 2021-11-16 15:24:08
 */
@Repository
@Mapper
public interface CategoryMapper extends BaseMapper<CategoryEntity> {

}
