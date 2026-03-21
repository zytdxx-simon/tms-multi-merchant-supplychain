package me.zhengjie.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import me.zhengjie.db.dao.TallySheetOperationLogDao;
import me.zhengjie.db.entity.TallySheetOperationLogEntity;
import me.zhengjie.db.mapper.TallySheetOperationLogMapper;
import org.springframework.stereotype.Service;

/**
 * 理货单操作日志(TallySheetOperationLog)表服务实现类
 *
 * @author surjur
 * @since 2022-03-08 17:54:14
 */
@Service
public class TallySheetOperationLogDaoImpl extends ServiceImpl<TallySheetOperationLogMapper, TallySheetOperationLogEntity> implements TallySheetOperationLogDao {

}
