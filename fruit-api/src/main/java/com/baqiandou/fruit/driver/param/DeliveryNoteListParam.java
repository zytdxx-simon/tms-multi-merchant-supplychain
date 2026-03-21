package com.baqiandou.fruit.driver.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class DeliveryNoteListParam extends BaseParam {

    /**
     * 状态 1待校核 2待支付货款 3待审查 4已完结 5已审查 6已关闭
     */
    private Integer status;

    /**
     * 配送状态 1待配送 2待送达 3已送达 4已取消
     */
    private Integer deliveryStatus;

    /**
     * 当前司机地址经度
     */
    private BigDecimal currentLon;

    /**
     * 当前司机地址纬度
     */
    private BigDecimal currentLat;

    /**
     * 搜索关键字
     */
    private String keyword;

    /**
     * 送货人电话<br/>
     * 不用前端传，数据库查询
     */
    private String deliveryPhone;
}
