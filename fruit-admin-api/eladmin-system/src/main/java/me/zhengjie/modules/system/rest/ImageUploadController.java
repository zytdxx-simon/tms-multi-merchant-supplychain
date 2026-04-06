package me.zhengjie.modules.system.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.zhengjie.exception.BadRequestException;
import me.zhengjie.utils.FileUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 图片上传到 fruit-admin-web/public/imgs 目录
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@Api(tags = "图片上传")
@RequestMapping("/api/upload")
@Component
public class ImageUploadController {

    /** 图片保存的物理路径，配置在 application-*.yml 中 */
    @Value("${image.save-path}")
    private String imageSavePath;

    /** 图片访问的 URL 前缀，配置在 application-*.yml 中 */
    @Value("${image.access-url-prefix}")
    private String imageAccessUrlPrefix;

    /**
     * 根据图片URL删除本地物理文件
     * @param imageUrl 图片完整URL（如 http://localhost:8013/imgs/20240101/abc.jpg）
     * @return 是否删除成功
     */
    public boolean deleteLocalImage(String imageUrl) {
        if (StringUtils.isEmpty(imageUrl)) {
            return false;
        }
        
        try {
            // 从URL中提取相对路径部分
            String relativePath = imageUrl.replace(imageAccessUrlPrefix + "/", "");
            
            // 构建物理文件路径
            File imgFile = new File(imageSavePath + relativePath);
            
            if (imgFile.exists()) {
                boolean deleted = imgFile.delete();
                if (deleted) {
                    log.info("成功删除本地图片: {}", imageUrl);
                } else {
                    log.warn("删除本地图片失败: {}", imageUrl);
                }
                return deleted;
            } else {
                log.warn("图片文件不存在: {}", imageUrl);
                return false;
            }
        } catch (Exception e) {
            log.error("删除本地图片异常: {}", imageUrl, e);
            return false;
        }
    }

    @PostMapping("/image")
    @ApiOperation("上传图片到本地")
    public ResponseEntity<Object> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("请选择要上传的图片");
        }
        // 验证是否为图片
        String suffix = FileUtil.getExtensionName(file.getOriginalFilename());
        if (!FileUtil.IMAGE.equals(FileUtil.getFileType(suffix))) {
            throw new BadRequestException("只能上传图片文件");
        }

        // 按日期分目录，生成唯一文件名
        String dateDir = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + suffix;
        String relativePath = dateDir + "/" + fileName;

        // 确保目录存在
        File dir = new File(imageSavePath + dateDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 保存文件
        File dest = new File(imageSavePath + relativePath);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            throw new BadRequestException("图片保存失败：" + e.getMessage());
        }

        // 拼接可访问的 URL
        String accessUrl = imageAccessUrlPrefix + "/" + relativePath;

        Map<String, String> result = new HashMap<>();
        result.put("url", accessUrl);
        result.put("name", fileName);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    /**
     * 本地开发时，提供静态图片访问（生产环境由 Nginx 提供）
     */
    @GetMapping("/static/imgs/**")
    @ApiOperation("访问本地图片")
    public ResponseEntity<Resource> getImage(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        // 截取 /static/imgs/ 后面的路径
        String prefix = "/fruit-admin/api/upload/static/imgs/";
        int idx = requestUri.indexOf(prefix);
        String relativePath = idx >= 0 ? requestUri.substring(idx + prefix.length()) : "";

        File imgFile = new File(imageSavePath + relativePath);
        if (!imgFile.exists()) {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new FileSystemResource(imgFile);
        // 根据后缀判断 Content-Type
        String suffix = FileUtil.getExtensionName(imgFile.getName());
        MediaType mediaType = "png".equalsIgnoreCase(suffix) ? MediaType.IMAGE_PNG
                : "gif".equalsIgnoreCase(suffix) ? MediaType.IMAGE_GIF
                : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(mediaType).body(resource);
    }
}
