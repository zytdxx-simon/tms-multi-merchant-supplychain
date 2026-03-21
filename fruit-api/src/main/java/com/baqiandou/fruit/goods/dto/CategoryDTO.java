package com.baqiandou.fruit.goods.dto;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 分类表(Category)表实体类
 *
 * @author surjur
 * @since 2021-11-16 15:24:07
 */
@Data
@Accessors(chain = true)
public class CategoryDTO {
    /**
     * 分类id
     */
    private Integer categoryId;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 上级分类id
     */
    private Integer parentId;

    /**
     * 描述
     */
    private String description;

    /**
     * 图片
     */
    private String catpic;

    /**
     * 权重
     */
    private Integer weight;
}
