package com.baqiandou.fruit.user.controller;

import com.baqiandou.fruit.common.util.JsonResult;
import com.baqiandou.fruit.common.util.LogUtil;
import com.baqiandou.fruit.user.dto.UserDTO;
import com.baqiandou.fruit.user.param.LoginParam;
import com.baqiandou.fruit.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

/**
 * @author surjur
 */
@RestController
@RequestMapping(value = "/user")
@Validated
@Slf4j
public class UserController {

    @Resource
    private UserService userService;

    @Resource
    private LogUtil logUtil;

    @PostMapping("/login")
    public JsonResult login(@RequestBody @Valid LoginParam loginParam, HttpServletResponse response) {
        try {
            UserDTO userDTO = userService.login(loginParam);
            //不向用户暴露加密盐
            userDTO.setLoginSalt(null);
            response.setHeader("x-auth-token", userDTO.getToken());
            return JsonResult.success(userDTO);
        } catch (Exception e) {
            logUtil.sendCustomLog("UserController.login.Exception", loginParam, null, e);
            return JsonResult.error(e.getMessage());
        }
    }

    /**
     * 获取用户信息
     * @return
     */
    @PostMapping("/getInfo")
    public JsonResult getInfo() {
        UserDTO user = userService.getInfo(null);
        user.setLoginSalt(null);
        return JsonResult.success(user);
    }

    /**
     * 重新登录(续登)
     * @param xAuthToken
     * @param response
     * @return
     */
    @PostMapping("/refreshLogin")
    public JsonResult refreshLogin(@RequestHeader("x-auth-token") String xAuthToken, HttpServletResponse response) {
        try {
            UserDTO userDTO = userService.refreshLogin(xAuthToken);
            //不向用户暴露加密盐
            userDTO.setLoginSalt(null);
            response.setHeader("x-auth-token", userDTO.getToken());
            return JsonResult.success(userDTO);
        } catch (Exception e) {
            logUtil.sendCustomLog("UserController.refresh.Exception", xAuthToken, null, e);
            return JsonResult.error(e.getMessage());
        }
    }
}
