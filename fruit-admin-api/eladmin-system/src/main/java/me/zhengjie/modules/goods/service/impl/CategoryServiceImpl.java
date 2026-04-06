/*
*  Copyright 2019-2020 Zheng Jie
*
*  Licensed under the Apache License, Version 2.0 (the "License");
*  you may not use this file except in compliance with the License.
*  You may obtain a copy of the License at
*
*  http://www.apache.org/licenses/LICENSE-2.0
*
*  Unless required by applicable law or agreed to in writing, software
*  distributed under the License is distributed on an "AS IS" BASIS,
*  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
*  See the License for the specific language governing permissions and
*  limitations under the License.
*/
package me.zhengjie.modules.goods.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import lombok.RequiredArgsConstructor;
import me.zhengjie.db.dao.CategoryDao;
import me.zhengjie.db.entity.CategoryEntity;
import me.zhengjie.modules.goods.domain.Category;
import me.zhengjie.modules.goods.repository.CategoryRepository;
import me.zhengjie.modules.goods.service.CategoryService;
import me.zhengjie.modules.goods.service.dto.CategoryDto;
import me.zhengjie.modules.goods.service.dto.CategoryQueryCriteria;
import me.zhengjie.modules.goods.service.mapstruct.CategoryMapper;
import me.zhengjie.modules.system.rest.ImageUploadController;
import me.zhengjie.utils.FileUtil;
import me.zhengjie.utils.PageUtil;
import me.zhengjie.utils.QueryHelp;
import me.zhengjie.utils.ValidationUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.*;

/**
* @website https://el-admin.vip
* @description 服务实现
* @author surjur
* @date 2021-12-09
**/
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Resource
    private CategoryDao categoryDao;

    @Resource
    private ImageUploadController imageUploadController;

    @Override
    public Map<String,Object> queryAll(CategoryQueryCriteria criteria, Pageable pageable){
        Page<Category> page = categoryRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder),pageable);
        return PageUtil.toPage(page.map(categoryMapper::toDto));
    }

    @Override
    public List<CategoryDto> queryAll(CategoryQueryCriteria criteria){
        return categoryMapper.toDto(categoryRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder)));
    }

    @Override
    public List<CategoryDto> indexList() {
        List<CategoryEntity> list = categoryDao.lambdaQuery()
                .eq(CategoryEntity::getType, 2)
                .eq(CategoryEntity::getIsDelete, 0)
                .orderByAsc(CategoryEntity::getWeight)
                .list();
        List<CategoryDto> categoryList = new ArrayList<>();
        list.forEach(categoryEntity -> {
            categoryList.add(BeanUtil.toBean(categoryEntity, CategoryDto.class));
        });

        return categoryList;
    }

    @Override
    public List<Tree<Integer>> normalList() {
        List<CategoryEntity> list = categoryDao.lambdaQuery()
                .eq(CategoryEntity::getType, 1)
                .eq(CategoryEntity::getIsDelete, 0)
                .orderByAsc(CategoryEntity::getWeight)
                .list();
        List<CategoryDto> categoryList = new ArrayList<>();
        list.forEach(categoryEntity -> {
            categoryList.add(BeanUtil.toBean(categoryEntity, CategoryDto.class));
        });

        TreeNodeConfig treeNodeConfig = new TreeNodeConfig();
        treeNodeConfig.setIdKey("categoryId")
                .setDeep(2);

        List<Tree<Integer>> tree = TreeUtil.build(categoryList, 0, treeNodeConfig, (object, treeNode) -> {
            treeNode.setId(object.getCategoryId());
            treeNode.setParentId(object.getParentId());
            treeNode.setName(object.getName());
            treeNode.putExtra("description", object.getDescription());
            treeNode.setWeight(object.getWeight());
        });

        return tree;
    }

    @Override
    @Transactional
    public CategoryDto findById(Integer categoryId) {
        Category category = categoryRepository.findById(categoryId).orElseGet(Category::new);
        ValidationUtil.isNull(category.getCategoryId(),"Category","categoryId",categoryId);
        return categoryMapper.toDto(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CategoryDto create(Category resources) {
        if (resources.getParentId() == null) {
            resources.setParentId(0);
        }
        resources.setCreateTime(new Date());
        return categoryMapper.toDto(categoryRepository.save(resources));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Category resources) {
        Category category = categoryRepository.findById(resources.getCategoryId()).orElseGet(Category::new);
        ValidationUtil.isNull( category.getCategoryId(),"Category","id",resources.getCategoryId());
        
        // 如果图片发生变化，删除旧图片
        String oldImg = category.getCatpic();
        String newImg = resources.getCatpic();
        if (!StringUtils.isEmpty(oldImg) && !oldImg.equals(newImg)) {
            imageUploadController.deleteLocalImage(oldImg);
        }
        
        category.copy(resources);
        resources.setUpdateTime(new Date());
        categoryRepository.save(category);
    }

    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer categoryId : ids) {
            Category category = categoryRepository.findById(categoryId).orElseGet(Category::new);
            ValidationUtil.isNull(category.getCategoryId(),"Category","categoryId",categoryId);
            
            // 删除分类时，同时删除分类图片
            String img = category.getCatpic();
            imageUploadController.deleteLocalImage(img);
            
            category.setIsDelete(1);
            category.setUpdateTime(new Timestamp(System.currentTimeMillis()));
            categoryRepository.save(category);
        }
    }

    @Override
    public void download(List<CategoryDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (CategoryDto category : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("分类名称", category.getName());
            map.put("描述", category.getDescription());
            map.put("上级分类id", category.getParentId());
            map.put("分类位置", category.getType());
            map.put("分类权重", category.getWeight());
            map.put("分类状态", category.getStatus());
            map.put("创建时间", category.getCreateTime());
            map.put("更新时间", category.getUpdateTime());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }
}