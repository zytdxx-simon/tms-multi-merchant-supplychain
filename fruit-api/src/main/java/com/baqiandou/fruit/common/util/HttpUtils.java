package com.baqiandou.fruit.common.util;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.baqiandou.fruit.common.exceptions.BizException;
import lombok.extern.slf4j.Slf4j;

/**
 * @author surjur
 */
@Slf4j
public class HttpUtils {

    private final static String RESULT_KEY_CODE = "code";

    private final static String RESULT_KEY_DATA = "data";

    private final static Integer SUCCESS_CODE_VALUE = 200;

    public static JSONObject post(String url, String param) {
        String result = HttpUtil.post(url, param);
        if(StrUtil.isNotEmpty(result)) {
            JSONObject resultJson = JSONObject.parseObject(result);
            if(resultJson.getInteger(RESULT_KEY_CODE).equals(SUCCESS_CODE_VALUE)) {
                return resultJson;
            }
        }

        log.error(result);

        throw new BizException("获取数据失败");
    }
}
