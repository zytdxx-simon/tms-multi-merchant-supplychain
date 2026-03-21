package me.zhengjie.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import me.zhengjie.db.dao.CategoryDao;
import me.zhengjie.db.dao.mapper.CategoryMapper;
import me.zhengjie.db.entity.CategoryEntity;
import org.springframework.stereotype.Service;

/**
 * 分类表(Category)表服务实现类
 *
 * @author wuping
 * @since 2022-02-04 13:10:24
 */
@Service
public class CategoryDaoImpl extends ServiceImpl<CategoryMapper, CategoryEntity> implements CategoryDao {

}
