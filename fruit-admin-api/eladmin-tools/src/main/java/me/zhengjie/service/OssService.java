package me.zhengjie.service;

import me.zhengjie.service.dto.UploadSignDTO;

/**
 * @author surjur
 */
public interface OssService {

    /**
     * 上传oss文件
     */
    UploadSignDTO uploadSign();

    boolean deleteObject(String objectName);
}
