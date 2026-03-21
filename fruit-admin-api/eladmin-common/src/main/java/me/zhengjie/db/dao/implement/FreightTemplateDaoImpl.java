package me.zhengjie.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import me.zhengjie.db.dao.FreightTemplateDao;
import me.zhengjie.db.entity.FreightTemplateEntity;
import me.zhengjie.db.mapper.FreightTemplateMapper;
import org.springframework.stereotype.Service;

/**
 * 运费模板(FreightTemplate)表服务实现类
 *
 * @author surjur
 * @since 2021-12-22 15:15:10
 */
@Service
public class FreightTemplateDaoImpl extends ServiceImpl<FreightTemplateMapper, FreightTemplateEntity> implements FreightTemplateDao {

}
