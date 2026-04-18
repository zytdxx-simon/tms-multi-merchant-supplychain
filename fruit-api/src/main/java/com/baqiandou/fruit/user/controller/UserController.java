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
        log.info("========== 【用户登录接口调试】 ==========");
        log.info("请求参数:");
        log.info("  loginType: {}", loginParam.getLoginType());
        log.info("  userType: {}", loginParam.getUserType());
        log.info("  openId: {}", loginParam.getOpenId());
        log.info("  phone: {}", loginParam.getPhone());
        log.info("  encryptedData: {}", loginParam.getEncryptedData() != null ? "****" : "null");
        log.info("  iv: {}", loginParam.getIv() != null ? "****" : "null");
        
        try {
            UserDTO userDTO = userService.login(loginParam);
            
            log.info("登录成功");
            log.info("  userInfoCode: {}", userDTO.getUserInfoCode());
            log.info("  phone: {}", userDTO.getPhone());
            log.info("  rolePermission: {}", userDTO.getRolePermission());
            log.info("  token: {}", userDTO.getToken() != null ? "****" : "null");
            
            //不向用户暴露加密盐
            userDTO.setLoginSalt(null);
            response.setHeader("x-auth-token", userDTO.getToken());
            
            log.info("token已设置到响应头");
            log.info("=========================================");
            
            return JsonResult.success(userDTO);
        } catch (Exception e) {
            log.error("用户登录失败", e);
            log.error("错误信息: {}", e.getMessage());
            log.info("=========================================");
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
