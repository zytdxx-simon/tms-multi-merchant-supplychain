package com.baqiandou.fruit.common.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baqiandou.fruit.common.db.dao.OpenCityDao;
import com.baqiandou.fruit.common.db.dao.mapper.OpenCityMapper;
import com.baqiandou.fruit.common.db.entity.OpenCityEntity;
import org.springframework.stereotype.Service;

/**
 * 开通区域表(OpenCity)表服务实现类
 *
 * @author surjur
 * @since 2021-11-17 10:26:11
 */
@Service
public class OpenCityDaoImpl extends ServiceImpl<OpenCityMapper, OpenCityEntity> implements OpenCityDao {

}
