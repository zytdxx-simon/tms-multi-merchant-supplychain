package com.baqiandou.fruit.user.service;

import com.baqiandou.fruit.user.dto.UserDTO;
import com.baqiandou.fruit.user.param.LoginParam;

/**
 * @author surjur
 */
public interface UserService {

    /**
     * 登录
     * @param loginParam
     * @return
     */
    UserDTO login(LoginParam loginParam);


    /**
     * 获取用户信息
     * @param userDTO
     * @return
     */
    UserDTO getInfo(UserDTO userDTO);


    /***
     * 重新登录(续登)
     * @return
     */
    UserDTO refreshLogin(String token);
}
