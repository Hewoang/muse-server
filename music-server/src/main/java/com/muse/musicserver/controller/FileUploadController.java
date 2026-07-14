package com.muse.musicserver.controller;

import com.muse.commonbase.result.Result;
import com.muse.musicserver.service.FileUploadService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/upload")
@Slf4j
public class FileUploadController {
    
    @Resource
    private FileUploadService fileUploadService;
    
    /**
     * 上传歌曲封面
     */
    @PostMapping("/cover")
    public Result<String> uploadCover(@RequestParam("file") MultipartFile file) {
        log.info("上传歌曲封面: {}", file.getOriginalFilename());
        return fileUploadService.uploadCover(file);
    }
    
    /**
     * 上传音频文件
     */
    @PostMapping("/audio")
    public Result<String> uploadAudio(@RequestParam("file") MultipartFile file) {
        log.info("上传音频: {}", file.getOriginalFilename());
        return fileUploadService.uploadAudio(file);
    }
    
    /**
     * 上传歌手头像
     */
    @PostMapping("/singer/avatar")
    public Result<String> uploadSingerAvatar(@RequestParam("file") MultipartFile file) {
        log.info("上传歌手头像: {}", file.getOriginalFilename());
        return fileUploadService.uploadSingerAvatar(file);
    }
    
    /**
     * 上传专辑封面
     */
    @PostMapping("/album/cover")
    public Result<String> uploadAlbumCover(@RequestParam("file") MultipartFile file) {
        log.info("上传专辑封面: {}", file.getOriginalFilename());
        return fileUploadService.uploadAlbumCover(file);
    }

    /**
     * 上传歌单封面
     */
    @PostMapping("/playlist/cover")
    public Result<String> uploadPlaylistCover(@RequestParam("file") MultipartFile file) {
        log.info("上传歌单封面: {}", file.getOriginalFilename());
        return fileUploadService.uploadPlaylistCover(file);
    }
    
    /**
     * 删除文件
     */
    @DeleteMapping("/delete")
    public Result<Void> deleteFile(@RequestParam("url") String url) {
        log.info("删除文件: {}", url);
        return fileUploadService.deleteFile(url);
    }
}
