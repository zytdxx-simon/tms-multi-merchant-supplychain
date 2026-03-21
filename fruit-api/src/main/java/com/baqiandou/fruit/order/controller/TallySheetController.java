package com.baqiandou.fruit.order.controller;

import com.baqiandou.fruit.common.util.IpUtil;
import com.baqiandou.fruit.common.util.JsonResult;
import com.baqiandou.fruit.order.dto.DateSignDTO;
import com.baqiandou.fruit.order.dto.GoodsPayDTO;
import com.baqiandou.fruit.order.dto.TallySheetDetailDTO;
import com.baqiandou.fruit.order.param.DateSignListParam;
import com.baqiandou.fruit.order.param.GoodsPayParam;
import com.baqiandou.fruit.order.param.TallySheetDetailParam;
import com.baqiandou.fruit.order.service.TallySheetService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

/**
 * @author surjur
 * <pre>
 *  收货单相关接口
 * </pre>
 */
@RestController
@RequestMapping(value = "/tallySheet")
@Validated
@Slf4j
public class TallySheetController {

    @Resource
    private TallySheetService tallySheetService;

    /**
     * 收货单日期标记
     * @return
     */
    @PostMapping("/dateSignList")
    public JsonResult dateSignList(@RequestBody @Valid DateSignListParam dateSignListParam) {
        List<DateSignDTO> dateSignDTOS = tallySheetService.dateSignList(dateSignListParam);

        return JsonResult.success(dateSignDTOS);
    }

    /**
     * 收货单详情
     * @param tallySheetDetailParam
     * @return
     */
    @PostMapping("/detail")
    public JsonResult detail(@RequestBody @Valid TallySheetDetailParam tallySheetDetailParam) {
        TallySheetDetailDTO detail = tallySheetService.detail(tallySheetDetailParam);

        return JsonResult.success(detail);
    }

    /**
     * 收货单货款支付
     * @param
     * @return
     */
    @PostMapping("/goodsPay")
    public JsonResult goodsPay(@RequestBody @Valid GoodsPayParam goodsPayParam, HttpServletRequest request) {
        goodsPayParam.setClientIp(IpUtil.getIpAddr(request));
        GoodsPayDTO goodsPayDTO = tallySheetService.goodsPay(goodsPayParam);

        return JsonResult.success(goodsPayDTO);
    }
}
