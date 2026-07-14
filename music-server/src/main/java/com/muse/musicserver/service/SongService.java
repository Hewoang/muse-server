package com.muse.musicserver.service;

import com.muse.commonbase.result.Result;
import com.muse.musicserver.dto.AddSongRequest;
import com.muse.musicserver.dto.SongQueryDTO;
import com.muse.commonbase.domain.Song;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface SongService {

    /**
     * 添加歌曲
     */
    Result addSong(AddSongRequest req);

    /**
     * 删除歌曲
     */
    Result deleteSong(Long songId);

    /**
     * 更新歌曲
     */
    Result updateSong(Song song);

    /**
     * 根据ID查询歌曲
     */
    Result getSongById(Long songId);

    /**
     * 分页查询歌曲（支持按歌曲名称筛选）- 返回完整信息（包含歌手、曲风列表）
     */
    Result getSongPage(SongQueryDTO queryDTO);

    /**
     * 查询所有歌曲
     */
    Result getAllSong();

    /**
     * 根据专辑ID查询歌曲列表
     */
    Result getSongsByAlbumId(Long albumId);

    /**
     * 根据歌单ID查询歌曲列表
     */
    Result getSongsByPlaylistId(Long playlistId);

    /**
     * 根据歌手ID查询歌曲列表
     */
    Result getSongsBySingerId(Long singerId);

    Result getSongsByIds(List<Long> ids);

    /**
     * 批量删除歌曲
     */
    Result batchDeleteSongs(List<Long> ids);

    /**
     * 随机获取歌曲列表
     */
    Result getRandSongPage(Integer pageNum, Integer pageSize);
}
