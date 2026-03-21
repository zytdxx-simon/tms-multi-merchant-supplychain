package com.baqiandou.fruit.tool.controller;

import com.baqiandou.fruit.common.util.JsonResult;
import com.baqiandou.fruit.tool.param.SendParam;
import com.baqiandou.fruit.tool.service.SmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @author surjur
 */
@RestController
@RequestMapping(value = "/sms")
@Validated
@Slf4j
public class SmsController {

    @Autowired
    private SmsService smsService;

    @PostMapping("/send")
    public JsonResult smsSend(@RequestBody @Valid SendParam sendParam) {
        smsService.send(sendParam);

        return JsonResult.success();
    }
}
