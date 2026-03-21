package com.baqiandou.fruit.common.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baqiandou.fruit.common.db.entity.TallySheetOperationLogEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 理货单操作日志(TallySheetOperationLog)表数据库访问层
 *
 * @author surjur
 * @since 2022-03-09 11:27:00
 */
@Repository
@Mapper
public interface TallySheetOperationLogMapper extends BaseMapper<TallySheetOperationLogEntity> {

}
