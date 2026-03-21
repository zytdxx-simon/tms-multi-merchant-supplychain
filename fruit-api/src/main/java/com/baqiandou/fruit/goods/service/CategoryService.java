package com.baqiandou.fruit.goods.service;

import cn.hutool.core.lang.tree.Tree;
import com.baqiandou.fruit.goods.dto.CategoryDTO;

import java.util.List;

/**
 * @author surjur
 */
public interface CategoryService {

    /**
     * 首页分类列表
     * @return
     */
    List<CategoryDTO> indexList();

    /**
     * 普通分类列表
     * @return
     */
    List<Tree<Integer>> list();
}
