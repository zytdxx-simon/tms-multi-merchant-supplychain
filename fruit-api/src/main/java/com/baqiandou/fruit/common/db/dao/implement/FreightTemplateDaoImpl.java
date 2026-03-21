package com.baqiandou.fruit.common.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baqiandou.fruit.common.db.dao.FreightTemplateDao;
import com.baqiandou.fruit.common.db.dao.mapper.FreightTemplateMapper;
import com.baqiandou.fruit.common.db.entity.FreightTemplateEntity;
import org.springframework.stereotype.Service;

/**
 * 运费模板(FreightTemplate)表服务实现类
 *
 * @author surjur
 * @since 2021-12-01 17:59:34
 */
@Service
public class FreightTemplateDaoImpl extends ServiceImpl<FreightTemplateMapper, FreightTemplateEntity> implements FreightTemplateDao {

}
