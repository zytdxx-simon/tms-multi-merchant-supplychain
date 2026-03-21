package me.zhengjie.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.zhengjie.db.entity.TallySheetOperationLogEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 理货单操作日志(TallySheetOperationLog)表数据库访问层
 *
 * @author surjur
 * @since 2022-03-08 17:54:13
 */
@Repository
@Mapper
public interface TallySheetOperationLogMapper extends BaseMapper<TallySheetOperationLogEntity> {

}
