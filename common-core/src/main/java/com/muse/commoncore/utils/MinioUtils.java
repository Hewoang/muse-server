package com.muse.commoncore.utils;

import com.muse.commoncore.config.MinioConfig;
import io.minio.*;
import io.minio.http.Method;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class MinioUtils {
    
    @Resource
    private io.minio.MinioClient minioClient;
    
    @Resource
    private MinioConfig minioConfig;
    
    // 允许的文件类型
    private static final String[] ALLOWED_IMAGE_TYPES = {"image/jpeg", "image/jpg", "image/png", "image/gif"};
    private static final String[] ALLOWED_AUDIO_TYPES = {"audio/mpeg", "audio/wav", "audio/flac", "audio/mp3"};
    
    /**
     * 初始化时创建存储桶
     */
    @PostConstruct
    public void init() {
        createBucketIfNotExists();
        log.info("MinIO 初始化完成");
    }
    
    /**
     * 创建存储桶（如果不存在）
     */
    private void createBucketIfNotExists() {
        try {
            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(minioConfig.getBucketName()).build());
            if (!found) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(minioConfig.getBucketName()).build());
                log.info("创建存储桶成功: {}", minioConfig.getBucketName());
            }
        } catch (Exception e) {
            log.error("创建存储桶失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 上传图片（最大 10MB）
     */
    public String uploadImage(MultipartFile file, String directory) throws Exception {
        validateFile(file, ALLOWED_IMAGE_TYPES, 10 * 1024 * 1024);
        return uploadFile(file, directory);
    }
    
    /**
     * 上传音频（最大 100MB）
     */
    public String uploadAudio(MultipartFile file) throws Exception {
        validateFile(file, ALLOWED_AUDIO_TYPES, 100 * 1024 * 1024);
        return uploadFile(file, "songs/");
    }
    
    /**
     * 上传文件（通用方法）
     */
    public String uploadFile(MultipartFile file, String directory) throws Exception {
        String fileName = generateFileName(file.getOriginalFilename());
        String objectName = directory + fileName;
        
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );
            
            log.info("文件上传成功: {}", objectName);
            return "/muse/"+objectName;
        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除文件
     */
    public void deleteFile(String fileUrl) {
        try {
            String objectName = extractObjectName(fileUrl);
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .build()
            );
            log.info("文件删除成功: {}", objectName);
        } catch (Exception e) {
            log.error("文件删除失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 获取预签名 URL
     */
    public String getPresignedUrl(String objectName, int expireSeconds) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .expiry(expireSeconds, TimeUnit.SECONDS)
                            .build()
            );
        } catch (Exception e) {
            log.error("获取预签名URL失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 验证文件类型和大小
     */
    private static void validateFile(MultipartFile file, String[] allowedTypes, long maxSize) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        
        String contentType = file.getContentType();
        boolean allowed = false;
        for (String type : allowedTypes) {
            if (type.equalsIgnoreCase(contentType)) {
                allowed = true;
                break;
            }
        }
        
        if (!allowed) {
            throw new IllegalArgumentException("不支持的文件类型: " + contentType);
        }
        
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("文件大小不能超过" + (maxSize / 1024 / 1024) + "MB");
        }
    }
    
    /**
     * 生成唯一文件名
     */
    private static String generateFileName(String originalFilename) {
//        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
//        return UUID.randomUUID().toString().replace("-", "") + extension;
        String name = originalFilename.substring(0, originalFilename.lastIndexOf("."));
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        return UUID.randomUUID().toString().replace("-", "") + "-" + name + extension;
    }
    
    /**
     * 从完整URL中提取对象名
     */
    private String extractObjectName(String fileUrl) {
        if (fileUrl.startsWith(minioConfig.getUrlPrefix())) {
            return fileUrl.substring(minioConfig.getUrlPrefix().length());
        }
        final String defaultPrefix = "/muse/";
        if (fileUrl.startsWith(defaultPrefix)) {
            return fileUrl.substring(defaultPrefix.length());
        }
        return fileUrl;
    }
}
