package com.baqiandou.fruit.common.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baqiandou.fruit.common.db.dao.TallySheetDao;
import com.baqiandou.fruit.common.db.entity.TallySheetEntity;
import com.baqiandou.fruit.common.db.mapper.TallySheetMapper;
import org.springframework.stereotype.Service;

/**
 * 理货单(后台)/送货单(司机)/收货单(用户)(TallySheet)表服务实现类
 *
 * @author makejava
 * @since 2021-12-05 17:50:04
 */
@Service
public class TallySheetDaoImpl extends ServiceImpl<TallySheetMapper, TallySheetEntity> implements TallySheetDao {

}