package com.baqiandou.fruit.common.db.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baqiandou.fruit.common.db.entity.FreightTemplateEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 运费模板(FreightTemplate)表数据库访问层
 *
 * @author surjur
 * @since 2021-12-01 17:59:34
 */
@Repository
@Mapper
public interface FreightTemplateMapper extends BaseMapper<FreightTemplateEntity> {

}
