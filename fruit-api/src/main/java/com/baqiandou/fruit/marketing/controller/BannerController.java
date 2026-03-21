package com.baqiandou.fruit.marketing.controller;

import com.baqiandou.fruit.common.db.entity.BannerEntity;
import com.baqiandou.fruit.common.util.JsonResult;
import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.marketing.param.BannerListParam;
import com.baqiandou.fruit.marketing.service.BannerService;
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
@RequestMapping(value = "/banner")
@Validated
@Slf4j
public class BannerController {

    @Autowired
    private BannerService bannerService;

    @PostMapping("/list")
    public JsonResult list(@RequestBody @Valid BannerListParam bannerListParam) {
        GnPage<BannerEntity> list = bannerService.list(bannerListParam);

        return JsonResult.success(list);
    }
}
