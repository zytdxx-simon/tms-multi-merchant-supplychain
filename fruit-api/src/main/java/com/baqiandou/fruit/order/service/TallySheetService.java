package com.baqiandou.fruit.order.service;

import com.baqiandou.fruit.order.dto.DateSignDTO;
import com.baqiandou.fruit.order.dto.GoodsPayDTO;
import com.baqiandou.fruit.order.dto.TallySheetDetailDTO;
import com.baqiandou.fruit.order.param.DateSignListParam;
import com.baqiandou.fruit.order.param.GoodsPayParam;
import com.baqiandou.fruit.order.param.TallySheetDetailParam;

import java.util.List;

/**
 * @author surjur
 */
public interface TallySheetService {

    /**
     * 理货单日期标记
     * @param dateSignListParam
     * @return
     */
    List<DateSignDTO> dateSignList(DateSignListParam dateSignListParam);

    /**
     * 理货单详情
     * @param tallySheetDetailParam
     * @return
     */
    TallySheetDetailDTO detail(TallySheetDetailParam tallySheetDetailParam);

    /**
     * 理货单详情
     * @param goodsPayParam
     * @return
     */
    GoodsPayDTO goodsPay(GoodsPayParam goodsPayParam);
}
