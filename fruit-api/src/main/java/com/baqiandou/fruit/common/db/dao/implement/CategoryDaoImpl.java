package com.baqiandou.fruit.common.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baqiandou.fruit.common.db.dao.CategoryDao;
import com.baqiandou.fruit.common.db.dao.mapper.CategoryMapper;
import com.baqiandou.fruit.common.db.entity.CategoryEntity;
import org.springframework.stereotype.Service;

/**
 * 分类表(Category)表服务实现类
 *
 * @author surjur
 * @since 2021-11-16 15:24:08
 */
@Service
public class CategoryDaoImpl extends ServiceImpl<CategoryMapper, CategoryEntity> implements CategoryDao {

}
