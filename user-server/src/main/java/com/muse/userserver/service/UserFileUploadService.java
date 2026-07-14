package com.muse.userserver.service;

import com.muse.commonbase.result.Result;
import org.springframework.web.multipart.MultipartFile;

public interface UserFileUploadService {
    
    /**
     * 上传用户头像
     */
    Result<String> uploadAvatar(MultipartFile file);
    
    /**
     * 删除用户头像
     */
    Result<Void> deleteAvatar(String fileUrl);
}
