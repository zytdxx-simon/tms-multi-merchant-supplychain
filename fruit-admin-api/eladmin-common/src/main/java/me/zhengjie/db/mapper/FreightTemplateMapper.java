package me.zhengjie.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.zhengjie.db.entity.FreightTemplateEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 运费模板(FreightTemplate)表数据库访问层
 *
 * @author surjur
 * @since 2021-12-22 15:15:10
 */
@Repository
@Mapper
public interface FreightTemplateMapper extends BaseMapper<FreightTemplateEntity> {

}
