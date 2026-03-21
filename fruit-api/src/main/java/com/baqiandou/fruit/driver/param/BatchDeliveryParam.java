package com.baqiandou.fruit.driver.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class BatchDeliveryParam extends BaseParam {

    /**
     * 收货单号列表
     */
    @NotEmpty(message = "送货单号不能为空")
    private List<String> tallySheetCodeList;
}
