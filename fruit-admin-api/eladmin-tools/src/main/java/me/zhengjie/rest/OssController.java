package me.zhengjie.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import me.zhengjie.annotation.Log;
import me.zhengjie.service.OssService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author surjur
 */
@Api(tags = "OSS管理")
@RestController
@RequestMapping(value = "/api/oss")
@Validated
@Slf4j
public class OssController {

    @Resource
    private OssService ossService;

    @Log("获得oss上传密钥")
    @ApiOperation(value = "获得oss上传密钥")
    @GetMapping(value = "/uploadSign")
    @PreAuthorize("@el.check('oss:uploadSign')")
    public ResponseEntity<Object> ossUploadSign() {
        return new ResponseEntity<>(ossService.uploadSign(), HttpStatus.OK);
    }

    @Log("删除oss对象")
    @ApiOperation(value = "删除oss对象")
    @GetMapping(value = "/deleteObject")
    @PreAuthorize("@el.check('oss:uploadSign')")
    public ResponseEntity<Object> deleteObject(String fullname) {
        return new ResponseEntity<>(ossService.deleteObject(fullname), HttpStatus.OK);
    }

}
