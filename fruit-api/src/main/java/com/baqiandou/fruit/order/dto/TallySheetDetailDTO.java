package com.baqiandou.fruit.order.dto;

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
public class TallySheetDetailDTO {

    /**
     * 收货单编码
     */
    private TallySheetDTO tallySheet;


    /**
     * 商品列表
     */
    private List<TallySheetGoodsDTO> tallySheetGoodsList;
}
