package com.baqiandou.fruit.tool.service;

import com.baqiandou.fruit.tool.dto.UploadSignDTO;
import com.baqiandou.fruit.tool.param.UploadSignParam;

/**
 * @author surjur
 */
public interface OssService {

    /**
     * 发送短信
     * @param uploadSignParam
     */
    UploadSignDTO uploadSign(UploadSignParam uploadSignParam);
}
