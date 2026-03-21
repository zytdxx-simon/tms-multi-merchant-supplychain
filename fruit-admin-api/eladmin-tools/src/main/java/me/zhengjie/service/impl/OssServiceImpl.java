package me.zhengjie.service.impl;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.common.utils.BinaryUtil;
import com.aliyun.oss.model.PolicyConditions;
import lombok.extern.slf4j.Slf4j;
import me.zhengjie.exception.BadRequestException;
import me.zhengjie.service.OssService;
import me.zhengjie.service.dto.UploadSignDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 用户信息接口
 * @author surjur
 */
@Slf4j
@Service
public class OssServiceImpl implements OssService {

    @Value("${oss.bucket}")
    private String bucket;

    @Value("${oss.end-point}")
    private String endPoint;

    @Value("${oss.access-key-id}")
    private String accessKeyId;

    @Value("${oss.access-key-secret}")
    private String accessKeySecret;

    @Override
    public UploadSignDTO uploadSign() {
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
            throw new BadRequestException(e.getMessage());
        } finally {
            ossClient.shutdown();
        }

        return uploadSignDTO;
    }


    @Override
    public boolean deleteObject(String objectName) {
        // 创建OSSClient实例。
      /*  String endPoint="oss-cn-beijing.aliyuncs.com";
        String accessKeyId="LTAI5t7KfDJQokGi25X6eHhY";
        String accessKeySecret="zrQASltZEK6jUPVPuFa3mntLpN01pq";
        String bucket="xianqinrong";*/
      String urlPre = "https://xianqinrong.oss-cn-beijing.aliyuncs.com/";
      if(objectName==null || objectName.equals("")){
          return false;
      }
      if(objectName.startsWith(urlPre)){
        objectName = objectName.substring(urlPre.length());
       }

        OSS ossClient = new OSSClientBuilder().build(endPoint, accessKeyId, accessKeySecret);
        boolean rebl = false;
        try {
            // 删除文件或目录。如果要删除目录，目录必须为空。
            ossClient.deleteObject(bucket, objectName);
            rebl = true;
        } catch (OSSException oe) {
            System.out.println("Caught an OSSException, which means your request made it to OSS, "
                    + "but was rejected with an error response for some reason.");
            System.out.println("Error Message:" + oe.getErrorMessage());
            System.out.println("Error Code:" + oe.getErrorCode());
            System.out.println("Request ID:" + oe.getRequestId());
            System.out.println("Host ID:" + oe.getHostId());
            rebl = false;
        } catch (ClientException ce) {
            System.out.println("Caught an ClientException, which means the client encountered "
                    + "a serious internal problem while trying to communicate with OSS, "
                    + "such as not being able to access the network.");
            System.out.println("Error Message:" + ce.getMessage());
            rebl = false;
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
        return rebl;
    }

    public static void main(String[] args) {
        //如下测试成功
        OssServiceImpl im = new OssServiceImpl();
        im.deleteObject("fruit-admin/20221217/5a2488d9232059eaa55fd605f1a50ce1.jpeg");
    }
}
