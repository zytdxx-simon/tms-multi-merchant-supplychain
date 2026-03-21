package me.zhengjie.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import me.zhengjie.db.dao.TallySheetDao;
import me.zhengjie.db.entity.TallySheetEntity;
import me.zhengjie.db.mapper.TallySheetMapper;
import org.springframework.stereotype.Service;

/**
 * 理货单(后台)/送货单(司机)/收货单(用户)(TallySheet)表服务实现类
 *
 * @author surjur
 * @since 2021-12-13 13:49:38
 */
@Service
public class TallySheetDaoImpl extends ServiceImpl<TallySheetMapper, TallySheetEntity> implements TallySheetDao {

}
