package com.baqiandou.fruit.tool.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.utils.BinaryUtil;
import com.aliyun.oss.model.PolicyConditions;
import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.util.LogUtil;
import com.baqiandou.fruit.common.util.Md5Util;
import com.baqiandou.fruit.tool.dto.UploadSignDTO;
import com.baqiandou.fruit.tool.param.UploadSignParam;
import com.baqiandou.fruit.tool.service.OssService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 用户信息接口
 * @author surjur
 */
@Slf4j
@Service
public class OssServiceImpl implements OssService {

    private final static String key = "v82g7ntpcjf610wq";

    @Value("${oss.bucket}")
    private String bucket;

    @Value("${oss.end-point}")
    private String endPoint;

    @Value("${oss.access-key-id}")
    private String accessKeyId;

    @Value("${oss.access-key-secret}")
    private String accessKeySecret;

    @Resource
    private LogUtil logUtil;

    @Override
    public UploadSignDTO uploadSign(UploadSignParam uploadSignParam) {
        String sign = Md5Util.md5(key + uploadSignParam.getTimestamp() + key);
        if (sign.equals(uploadSignParam.getSign())) {
            throw new BizException("签名错误");
        }

        UploadSignDTO uploadSignDTO = new UploadSignDTO();
        // 创建OSSClient实例。
        OSS ossClient = new OSSClientBuilder().build(endPoint, accessKeyId, accessKeySecret);
        try {
            long expireTime = 3600;
            long expireEndTime = System.currentTimeMillis() + expireTime * 1000;
            Date expiration = new Date(expireEndTime);
            // PostObject请求最大可支持的文件大小为5 GB，即CONTENT_LENGTH_RANGE为5*1024*1024*1024。
            PolicyConditions policyConds = new PolicyConditions();
            policyConds.addConditionItem(PolicyConditions.COND_CONTENT_LENGTH_RANGE, 0, 500 * 1024 * 1024);

            String postPolicy = ossClient.generatePostPolicy(expiration, policyConds);
            byte[] binaryData = postPolicy.getBytes("utf-8");
            String encodedPolicy = BinaryUtil.toBase64String(binaryData);
            String postSignature = ossClient.calculatePostSignature(postPolicy);

            uploadSignDTO.setHost("https://" + bucket + "." + endPoint)
                    .setSignature(postSignature)
                    .setPolicy(encodedPolicy)
                    .setOssAccessKeyId(accessKeyId)
                    .setExpire(expiration);

        } catch (Exception e) {
            logUtil.sendCustomLog("OssServiceImpl.uploadSign.Exception", uploadSignParam, null, e);
        } finally {
            ossClient.shutdown();
        }

        return uploadSignDTO;
    }
}
