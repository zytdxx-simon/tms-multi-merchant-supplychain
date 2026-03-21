package com.baqiandou.fruit.common.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baqiandou.fruit.common.db.dao.TallySheetOperationLogDao;
import com.baqiandou.fruit.common.db.entity.TallySheetOperationLogEntity;
import com.baqiandou.fruit.common.db.mapper.TallySheetOperationLogMapper;
import org.springframework.stereotype.Service;

/**
 * 理货单操作日志(TallySheetOperationLog)表服务实现类
 *
 * @author surjur
 * @since 2022-03-09 11:27:00
 */
@Service
public class TallySheetOperationLogDaoImpl extends ServiceImpl<TallySheetOperationLogMapper, TallySheetOperationLogEntity> implements TallySheetOperationLogDao {

}
