package com.muse.musicserver.service;

import com.muse.commonbase.result.Result;
import org.springframework.stereotype.Service;

@Service
public interface SongGenresService {

    /**
     * 关联歌曲和曲风
     */
    Result addSongGenres(Long songId, Long genreId);

    /**
     * 取消歌曲和曲风关联
     */
    Result deleteSongGenres(Long songId, Long genreId);

    /**
     * 根据歌曲ID查询关联的曲风列表
     */
    Result getGenresBySongId(Long songId);

    /**
     * 根据曲风ID查询关联的歌曲列表
     */
    Result getSongsByGenreId(Long genreId);
}
