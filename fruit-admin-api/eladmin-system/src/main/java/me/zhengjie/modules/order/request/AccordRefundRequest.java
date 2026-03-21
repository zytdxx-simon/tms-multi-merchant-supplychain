package me.zhengjie.modules.order.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class AccordRefundRequest {

    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("订单商品序号")
    private String orderGoodsId;

    /**
     * 区域/活动商品编码
     */
    @ApiModelProperty("区域/活动商品编码")
    private String goodsInfoCode;

    /**
     * 退款方式 1仅退货 2仅退款 3退货退款
     */
    @ApiModelProperty("退款方式 1仅退货 2仅退款 3退货退款")
    private Integer type;

    /**
     * 退货数量
     */
    @ApiModelProperty("退货数量")
    private Integer refundNum;

    /**
     * 退款原因
     */
    @ApiModelProperty("退款原因")
    private String refundReason;

    /**
     * 图片信息
     */
    @ApiModelProperty("图片信息, 例如 http://123,http://123")
    private String refundImgs;
}
