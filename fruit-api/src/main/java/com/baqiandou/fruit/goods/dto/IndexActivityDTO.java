package com.baqiandou.fruit.goods.dto;

import com.baqiandou.fruit.common.vo.GnPage;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class IndexActivityDTO {

    private String activityTitle;

    private String activityDescription;

    private GnPage<GoodsInfoListDTO> page;
}
