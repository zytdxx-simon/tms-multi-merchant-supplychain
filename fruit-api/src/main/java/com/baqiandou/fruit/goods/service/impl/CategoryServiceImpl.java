package com.baqiandou.fruit.goods.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import com.baqiandou.fruit.common.db.dao.CategoryDao;
import com.baqiandou.fruit.common.db.entity.CategoryEntity;
import com.baqiandou.fruit.common.enumm.StatusEnum;
import com.baqiandou.fruit.goods.dto.CategoryDTO;
import com.baqiandou.fruit.goods.enums.CategoryTypeEnum;
import com.baqiandou.fruit.goods.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 分类实现
 * @author surjur
 */
@Slf4j
@Service
public class CategoryServiceImpl implements CategoryService {

    @Resource
    private CategoryDao categoryDao;

    @Override
    public List<CategoryDTO> indexList() {
        List<CategoryEntity> list = categoryDao.lambdaQuery()
                .eq(CategoryEntity::getStatus, StatusEnum.NORMAL.getValue())
                .eq(CategoryEntity::getType, CategoryTypeEnum.INDEX.getValue())
                .eq(CategoryEntity::getIsDelete, 0)
                .orderByAsc(CategoryEntity::getWeight)
                .list();
        List<CategoryDTO> categoryList = new ArrayList<>();
        list.forEach(categoryEntity -> {
            categoryList.add(BeanUtil.toBean(categoryEntity, CategoryDTO.class));
        });

        return categoryList;
    }

    @Override
    public List<Tree<Integer>> list() {
        List<CategoryEntity> list = categoryDao.lambdaQuery()
                .eq(CategoryEntity::getStatus, StatusEnum.NORMAL.getValue())
                .eq(CategoryEntity::getType, CategoryTypeEnum.INDEX.getValue())//取所有的首页分类
                .eq(CategoryEntity::getIsDelete, 0)
                .orderByAsc(CategoryEntity::getWeight)
                .list();
        List<CategoryDTO> categoryList = new ArrayList<>();
        list.forEach(categoryEntity -> {
            categoryList.add(BeanUtil.toBean(categoryEntity, CategoryDTO.class));
        });

        TreeNodeConfig treeNodeConfig = new TreeNodeConfig();
        treeNodeConfig.setIdKey("categoryId")
                .setDeep(2);

        List<Tree<Integer>> tree = TreeUtil.build(categoryList, 0, treeNodeConfig, (object, treeNode) -> {
            treeNode.setId(object.getCategoryId());
            treeNode.setParentId(object.getParentId());
            treeNode.setName(object.getName());
            treeNode.putExtra("catpic", object.getCatpic());
            treeNode.putExtra("description", object.getDescription());
            treeNode.setWeight(object.getWeight());
        });

        return tree;
    }
}
