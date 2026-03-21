package com.baqiandou.fruit.common.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baqiandou.fruit.common.db.dao.TallySheetGoodsDao;
import com.baqiandou.fruit.common.db.entity.TallySheetGoodsEntity;
import com.baqiandou.fruit.common.db.mapper.TallySheetGoodsMapper;
import org.springframework.stereotype.Service;

/**
 * 收货单商品表(TallySheetGoods)表服务实现类
 *
 * @author surjur
 * @since 2021-11-30 15:12:27
 */
@Service
public class TallySheetGoodsDaoImpl extends ServiceImpl<TallySheetGoodsMapper, TallySheetGoodsEntity> implements TallySheetGoodsDao {

}
