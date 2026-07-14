package com.muse.musicserver.service;

import com.muse.commonbase.result.Result;
import org.springframework.web.multipart.MultipartFile;

public interface FileUploadService {
    
    /**
     * 上传歌曲封面
     */
    Result<String> uploadCover(MultipartFile file);
    
    /**
     * 上传音频文件
     */
    Result<String> uploadAudio(MultipartFile file);
    
    /**
     * 上传歌手头像
     */
    Result<String> uploadSingerAvatar(MultipartFile file);
    
    /**
     * 上传歌单封面
     */
    Result<String> uploadPlaylistCover(MultipartFile file);
    
    /**
     * 上传专辑封面
     */
    Result<String> uploadAlbumCover(MultipartFile file);

    /**
     * 删除文件
     */
    Result<Void> deleteFile(String fileUrl);
}
