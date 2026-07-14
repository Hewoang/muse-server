package com.muse.musicserver.service;

import com.muse.commonbase.result.Result;
import org.springframework.stereotype.Service;

@Service
public interface ArtistSongService {

    /**
     * 关联歌手和歌曲
     */
    Result addArtistSong(Long artistId, Long songId);

    /**
     * 取消歌手和歌曲关联
     */
    Result deleteArtistSong(Long artistId, Long songId);

    /**
     * 根据歌曲ID查询关联的歌手列表
     */
    Result getArtistsBySongId(Long songId);

    /**
     * 根据歌手ID查询关联的歌曲列表
     */
    Result getSongsByArtistId(Long artistId);
}
