package com.baqiandou.fruit.driver.service;

import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.driver.dto.DeliveryNoteCollectDTO;
import com.baqiandou.fruit.driver.dto.DeliveryNoteDetailDTO;
import com.baqiandou.fruit.driver.dto.DeliveryNoteListDTO;
import com.baqiandou.fruit.driver.param.*;
import com.baqiandou.fruit.order.dto.TallySheetGoodsDTO;

/**
 * @author surjur
 */
public interface DeliveryNoteService {

    /**
     * 配送订单列表
     *
     * @param deliveryNoteListParam
     * @return
     */
    GnPage<DeliveryNoteListDTO> list(DeliveryNoteListParam deliveryNoteListParam);

    /**
     * 批量开始配送
     *
     * @param batchDeliveryParam
     */
    void batchDelivery(BatchDeliveryParam batchDeliveryParam);

    /**
     * 采集收货单
     *
     * @param collectTallySheetParam
     */
    DeliveryNoteCollectDTO collect(CollectTallySheetParam collectTallySheetParam);

    /**
     * 收货单详情
     * @param deliverNoteDetailParam
     * @return
     */
    DeliveryNoteDetailDTO detail(DeliverNoteDetailParam deliverNoteDetailParam);

    /**
     * 收货单单个商品详情
     * @param singleGoodsDetailParam
     * @return
     */
    TallySheetGoodsDTO singleGoodsDetail(SingleGoodsDetailParam singleGoodsDetailParam);

    /**
     * 商品扫码校核
     * @param goodsCheckParam
     * @return
     */
    void goodsScanCheck(GoodsCheckParam goodsCheckParam);

    /**
     * 商品校核
     * @param goodsCheckParam
     * @return
     */
    void goodsCheck(GoodsCheckParam goodsCheckParam);

    /**
     * 校核提交
     * @param submitParam
     * @return
     */
    void submit(SubmitParam submitParam);

    /**
     * 出示付款码
     * @param showPaymentCodeParam
     * @return
     */
    String showPaymentCode(ShowPaymentCodeParam showPaymentCodeParam);

    /**
     * 备注
     * @param remarkParam
     * @return
     */
    void remark(RemarkParam remarkParam);

}
