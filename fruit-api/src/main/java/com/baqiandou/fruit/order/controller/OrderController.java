package com.baqiandou.fruit.order.controller;

import com.baqiandou.fruit.common.util.IpUtil;
import com.baqiandou.fruit.common.util.JsonResult;
import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.order.dto.*;
import com.baqiandou.fruit.order.param.*;
import com.baqiandou.fruit.order.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

/**
 * @author surjur
 */
@RestController
@RequestMapping(value = "/order")
@Validated
@Slf4j
public class OrderController {

    @Resource
    private OrderService orderService;

    /**
     * 订单确认
     * @return
     */
    @PostMapping("/confirm")
    public JsonResult confirm(@RequestBody @Valid OrderConfirmParam orderConfirmParam) {
        OrderConfirmDTO orderConfirmDTO = orderService.confirm(orderConfirmParam);

        return JsonResult.success(orderConfirmDTO);
    }

    /**
     * 订单创建
     * @param orderCreateParam
     * @return
     */
    @PostMapping("/create")
    public JsonResult create(@RequestBody @Valid OrderCreateParam orderCreateParam) {
        OrderCreateDTO orderCreateDTO = orderService.create(orderCreateParam);

        return JsonResult.success(orderCreateDTO);
    }

    /**
     * 支付订单运费
     * @param payFreightParam
     * @param request
     * @return
     */
    @PostMapping("/payFreight")
    public JsonResult payFreight(@RequestBody @Valid PayFreightParam payFreightParam, HttpServletRequest request) {
        payFreightParam.setClientIp(IpUtil.getIpAddr(request));
        PayFreightDTO payFreightDTO = orderService.payFreight(payFreightParam);

        return JsonResult.success(payFreightDTO);
    }

    @PostMapping("/cancel")
    public JsonResult cancel(@RequestBody @Valid OrderCancelParam orderCancelParam) {
        OrderCancelDTO cancel = orderService.cancel(orderCancelParam);

        return JsonResult.success(cancel);
    }


    /**
     * 订单列表
     * @param orderListParam
     * @return
     */
    @PostMapping("/list")
    public JsonResult list(@RequestBody @Valid OrderListParam orderListParam) {
        GnPage<OrderInfoSimpleDTO> list = orderService.list(orderListParam);

        return JsonResult.success(list);
    }

    @PostMapping("/detail")
    public JsonResult detail(@RequestBody @Valid OrderDetailParam orderDetailParam) {
        OrderDetailDTO detail = orderService.detail(orderDetailParam);

        return JsonResult.success(detail);
    }

    /**
     * 我的订单红点
     * @return
     */
    @PostMapping("/redDot")
    public JsonResult redDot() {
        RedDotDTO redDotDTO = orderService.redDot();

        return JsonResult.success(redDotDTO);
    }

    /**
     * B2B支付成功后更新订单状态（由前端支付成功回调调用）
     * @param param 包含orderNo的对象
     * @return
     */
    @PostMapping("/updateB2bPayStatus")
    public JsonResult updateB2bPayStatus(@RequestBody Map<String, String> param) {
        String orderNo = param.get("orderNo");
        log.info("【B2B支付成功回调】更新订单状态, 订单号: {}", orderNo);
        orderService.updateB2bPaySuccess(orderNo);
        return JsonResult.success();
    }
}
