package me.zhengjie.db.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 分类表(Category)表实体类
 *
 * @author wuping
 * @since 2022-02-04 13:10:23
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("category")
public class CategoryEntity extends Model<CategoryEntity> {
    /**
     * 分类id
     */
    @TableId(type = IdType.AUTO)
    private Integer categoryId;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 描述
     */
    private String description;

    /**
     * 上级分类id
     */
    private Integer parentId;

    /**
     * 分类类别 1普通分类 2首页分类
     */
    private String type;

    /**
     * 权重
     */
    private Integer weight;

    /**
     * 1启用 2不启用
     */
    private Integer status;

    /**
     * 是否已删除 0未删除 1已删除
     */
    private Integer isDelete;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;


    /**
     * 获取主键值
     *
     * @return 主键值
     */
    @Override
    protected Serializable pkVal() {
        return this.categoryId;
    }
}
