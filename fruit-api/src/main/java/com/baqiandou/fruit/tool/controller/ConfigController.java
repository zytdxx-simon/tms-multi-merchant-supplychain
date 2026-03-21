package com.baqiandou.fruit.tool.controller;

import com.baqiandou.fruit.common.param.BaseParam;
import com.baqiandou.fruit.common.util.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * @author surjur
 */
@RestController
@RequestMapping(value = "/config")
@Validated
@Slf4j
public class ConfigController {

    @PostMapping("/general")
    public JsonResult general(@RequestBody @Valid BaseParam baseParam) {
        Map<String, Object> map = new HashMap<>();
        Map<String, Object> kefuMap = new HashMap<>();
        kefuMap.put("time", "08:00-22:00");
        kefuMap.put("phone", "13034603080");
        map.put("kefu", kefuMap);

        return JsonResult.success(map);
    }
}
