package com.muse.userserver.controller;

import com.muse.commonbase.result.Result;
import com.muse.userserver.service.UserFileUploadService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/user/upload")
@Slf4j
public class UserFileUploadController {
    
    @Resource
    private UserFileUploadService userFileUploadService;
    
    /**
     * 上传用户头像
     */
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        log.info("上传用户头像: {}", file.getOriginalFilename());
        return userFileUploadService.uploadAvatar(file);
    }
    
    /**
     * 删除用户头像
     */
    @DeleteMapping("/avatar")
    public Result<Void> deleteAvatar(@RequestParam("url") String url) {
        log.info("删除用户头像: {}", url);
        return userFileUploadService.deleteAvatar(url);
    }
}
