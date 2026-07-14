package com.muse.userserver.service.impl;

import com.muse.commonbase.result.Result;
import com.muse.commoncore.utils.MinioUtils;
import com.muse.userserver.service.UserFileUploadService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@Slf4j
public class UserFileUploadServiceImpl implements UserFileUploadService {
    
    @Resource
    private MinioUtils minioUtils;
    
    @Override
    public Result<String> uploadAvatar(MultipartFile file) {
        try {
            String url = minioUtils.uploadImage(file, "userAvatar/");
            log.info("用户头像上传成功: {}", url);
            return Result.success("头像上传成功", url);
        } catch (Exception e) {
            log.error("用户头像上传失败: {}", e.getMessage(), e);
            return Result.error("头像上传失败: " + e.getMessage());
        }
    }
    
    @Override
    public Result<Void> deleteAvatar(String fileUrl) {
        try {
            minioUtils.deleteFile(fileUrl);
            return Result.success();
        } catch (Exception e) {
            log.error("头像删除失败: {}", e.getMessage(), e);
            return Result.error("头像删除失败: " + e.getMessage());
        }
    }
}
