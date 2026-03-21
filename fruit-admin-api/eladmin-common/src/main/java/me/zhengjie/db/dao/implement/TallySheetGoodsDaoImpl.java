package me.zhengjie.db.dao.implement;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import me.zhengjie.db.dao.TallySheetGoodsDao;
import me.zhengjie.db.entity.TallySheetGoodsEntity;
import me.zhengjie.db.mapper.TallySheetGoodsMapper;
import org.springframework.stereotype.Service;

/**
 * 收货单商品表(TallySheetGoods)表服务实现类
 *
 * @author surjur
 * @since 2021-12-13 13:49:54
 */
@Service
public class TallySheetGoodsDaoImpl extends ServiceImpl<TallySheetGoodsMapper, TallySheetGoodsEntity> implements TallySheetGoodsDao {

}
