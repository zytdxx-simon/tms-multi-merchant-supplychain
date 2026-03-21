package com.baqiandou.fruit.tool.controller;

import com.baqiandou.fruit.common.util.JsonResult;
import com.baqiandou.fruit.tool.dto.UploadSignDTO;
import com.baqiandou.fruit.tool.param.UploadSignParam;
import com.baqiandou.fruit.tool.service.OssService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author surjur
 */
@RestController
@RequestMapping(value = "/oss")
@Validated
@Slf4j
public class OssController {

    @Resource
    private OssService ossService;

    @PostMapping("/uploadSign")
    public JsonResult ossUploadSign(@RequestBody @Valid UploadSignParam uploadSignParam) {
        UploadSignDTO uploadSignDTO = ossService.uploadSign(uploadSignParam);

        return JsonResult.success(uploadSignDTO);
    }
}
