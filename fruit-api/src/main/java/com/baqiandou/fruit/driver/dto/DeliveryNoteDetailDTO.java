package com.baqiandou.fruit.driver.dto;

import com.baqiandou.fruit.order.dto.TallySheetDTO;
import com.baqiandou.fruit.order.dto.TallySheetGoodsDTO;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
public class DeliveryNoteDetailDTO {

    /**
     * 送货单详情
     */
    private TallySheetDTO tallySheet;


    /**
     * 送货单商品列表
     */
    private List<TallySheetGoodsDTO> tallySheetGoodsList;
}
