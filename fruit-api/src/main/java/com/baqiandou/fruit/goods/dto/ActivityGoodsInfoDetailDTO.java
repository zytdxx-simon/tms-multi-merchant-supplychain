package com.baqiandou.fruit.goods.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 区域商品信息表详情DTO
 *
 * @author surjur
 * @since 2021-11-18 11:21:26
 */
@Data
@Accessors(chain = true)
public class ActivityGoodsInfoDetailDTO extends GoodsInfoDetailDTO {

    /**
     * 活动标题
     */
    private String activityTitle;

    /**
     * 活动前缀
     */
    private String activityPrefix;

    /**
     * 活动开始时间
     */
    private Date startTime;

    /**
     * 活动结束时间
     */
    private Date endTime;
}
