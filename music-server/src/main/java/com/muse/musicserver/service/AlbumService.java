package com.muse.musicserver.service;

import com.muse.commonbase.result.Result;
import com.muse.musicserver.entity.Album;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface AlbumService {

    /**
     * 添加专辑
     */
    Result addAlbum(Album album);

    /**
     * 删除专辑
     */
    Result deleteAlbum(Long albumId);

    /**
     * 更新专辑
     */
    Result updateAlbum(Album album);

    /**
     * 根据ID查询专辑
     */
    Result getAlbumById(Long albumId);

    /**
     * 分页查询专辑
     */
    Result getAlbumPage(Integer pageNum, Integer pageSize, String albumName);

    Result getAlbumPage(Integer pageNum, Integer pageSize);

    /**
     * 查询所有专辑
     */
    Result getAllAlbum();

    /**
     * 随机查询指定数量的专辑
     */
    Result getRandomAlbums(Integer limit);

    /**
     * 批量删除专辑
     */
    Result batchDeleteAlbums(List<Long> ids);

    /**
     * 根据ID查询专辑详情（包含歌手信息）
     */
    Result getAlbumDetailById(Long albumId);

    /**
     * 根据歌手ID查询专辑列表
     */
    Result getAlbumsBySingerId(Long singerId);
}
