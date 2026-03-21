package com.baqiandou.fruit.goods.controller;

import cn.hutool.core.lang.tree.Tree;
import com.baqiandou.fruit.common.util.JsonResult;
import com.baqiandou.fruit.goods.dto.CategoryDTO;
import com.baqiandou.fruit.goods.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author surjur
 */
@RestController
@RequestMapping(value = "/category")
@Validated
@Slf4j
public class CategoryController {

    @Resource
    private CategoryService categoryService;

    /**
     * 首页分类
     * @return
     */
    @PostMapping("/indexList")
    public JsonResult indexList() {
        List<CategoryDTO> categoryDTOList = categoryService.indexList();

        return JsonResult.success(categoryDTOList);
    }

    /**
     * 分类
     */
    @PostMapping("/list")
    public JsonResult list() {
        List<Tree<Integer>> list = categoryService.list();

        return JsonResult.success(list);
    }
}
