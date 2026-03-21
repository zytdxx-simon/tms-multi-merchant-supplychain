package com.baqiandou.fruit.tool.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class UploadSignDTO {

    /**
     * 填写存储空间的访问域名
     */
    private String host;

    private String signature;

    private String ossAccessKeyId;

    private String policy;

    private Date expire;
}
