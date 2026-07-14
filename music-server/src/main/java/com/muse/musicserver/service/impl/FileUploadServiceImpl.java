package com.muse.musicserver.service.impl;

import com.muse.commonbase.result.Result;
import com.muse.commoncore.utils.MinioUtils;
import com.muse.musicserver.service.FileUploadService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@Slf4j
public class FileUploadServiceImpl implements FileUploadService {
    
    @Resource
    private MinioUtils minioUtils;
    
    @Override
    public Result<String> uploadCover(MultipartFile file) {
        try {
            String url = minioUtils.uploadImage(file, "songCovers/");
            log.info("歌曲封面上传成功: {}", url);
            return Result.success("封面上传成功", url);
        } catch (Exception e) {
            log.error("封面上传失败: {}", e.getMessage(), e);
            return Result.error("封面上传失败: " + e.getMessage());
        }
    }
    
    @Override
    public Result<String> uploadAudio(MultipartFile file) {
        try {
            String url = minioUtils.uploadAudio(file);
            log.info("音频上传成功: {}", url);
            return Result.success("音频上传成功", url);
        } catch (Exception e) {
            log.error("音频上传失败: {}", e.getMessage(), e);
            return Result.error("音频上传失败: " + e.getMessage());
        }
    }
    
    @Override
    public Result<String> uploadSingerAvatar(MultipartFile file) {
        try {
            String url = minioUtils.uploadImage(file, "artists/");
            log.info("歌手头像上传成功: {}", url);
            return Result.success("头像上传成功", url);
        } catch (Exception e) {
            log.error("歌手头像上传失败: {}", e.getMessage(), e);
            return Result.error("头像上传失败: " + e.getMessage());
        }
    }
    
    @Override
    public Result<String> uploadAlbumCover(MultipartFile file) {
        try {
            String url = minioUtils.uploadImage(file, "albumCovers/");
            log.info("专辑封面上传成功: {}", url);
            return Result.success("专辑封面上传成功", url);
        } catch (Exception e) {
            log.error("专辑封面上传失败: {}", e.getMessage(), e);
            return Result.error("专辑封面上传失败: " + e.getMessage());
        }
    }

    @Override
    public Result<String> uploadPlaylistCover(MultipartFile file) {
        try {
            String url = minioUtils.uploadImage(file, "playlists/");
            log.info("歌单封面上传成功: {}", url);
            return Result.success("歌单封面上传成功", url);
        } catch (Exception e) {
            log.error("歌单封面上传失败: {}", e.getMessage(), e);
            return Result.error("歌单封面上传失败: " + e.getMessage());
        }
    }
    
    @Override
    public Result<Void> deleteFile(String fileUrl) {
        try {
            minioUtils.deleteFile(fileUrl);
            return Result.success();
        } catch (Exception e) {
            log.error("文件删除失败: {}", e.getMessage(), e);
            return Result.error("文件删除失败: " + e.getMessage());
        }
    }
}
