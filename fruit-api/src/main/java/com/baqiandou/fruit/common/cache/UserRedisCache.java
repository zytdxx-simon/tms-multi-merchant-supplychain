package com.baqiandou.fruit.common.cache;

import com.alibaba.fastjson.JSONObject;
import com.baqiandou.fruit.common.enumm.redis.RedisKey;
import com.baqiandou.fruit.user.dto.UserDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @author surjur
 */
@Slf4j
@Component
public class UserRedisCache {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    public void setIdUser(UserDTO userDTO){
        ValueOperations<String, String> ops = redisTemplate.opsForValue();
        log.info("设置缓存：" + RedisKey.ID_USER.getValue() + userDTO.getUserInfoCode() + "_" + userDTO.getChannel() + " " + JSONObject.toJSONString(userDTO));
        ops.set(RedisKey.ID_USER.getValue() + userDTO.getUserInfoCode() + "_" + userDTO.getChannel(), JSONObject.toJSONString(userDTO), 24, TimeUnit.HOURS);
    }

    public UserDTO getUserById(UserDTO userDTO){
        ValueOperations<String, String> ops = redisTemplate.opsForValue();
        String s = ops.get(RedisKey.ID_USER.getValue() + userDTO.getUserInfoCode() + "_" + userDTO.getChannel());
        if(s == null || s.isEmpty()){
            return null;
        }
        return JSONObject.parseObject(s, UserDTO.class);
    }

    public void deleteUserId(UserDTO userDTO){
        log.info("清除缓存：" + RedisKey.ID_USER.getValue() + userDTO.getUserInfoCode() + "_" + userDTO.getChannel());
        redisTemplate.delete(RedisKey.ID_USER.getValue() + userDTO.getUserInfoCode() + "_" + userDTO.getChannel());
    }
}
