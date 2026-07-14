package com.muse.musicserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.muse.commonbase.result.Result;
import com.muse.musicserver.entity.Playlist;

import java.util.List;

/**
 * 歌单 Service 接口
 */
public interface PlaylistService extends IService<Playlist> {

    /**
     * 创建歌单
     */
    Result createPlaylist(Playlist playlist);

    /**
     * 更新歌单
     */
    Result updatePlaylist(Playlist playlist);

    /**
     * 删除歌单
     */
    Result deletePlaylist(Long playlistId);

    /**
     * 获取用户创建的歌单列表
     */
    Result getUserPlaylists(Integer pageNum, Integer pageSize);

    /**
     * 获取歌单详情
     */
    Result getPlaylistDetail(Long playlistId);

    /**
     * 向歌单添加歌曲
     */
    Result addSongToPlaylist(Long playlistId, Long songId);

    /**
     * 批量向歌单添加歌曲
     */
    Result addSongsToPlaylist(Long playlistId, Long[] songIds);

    /**
     * 从歌单移除歌曲
     */
    Result removeSongFromPlaylist(Long playlistId, Long songId);

    /**
     * 获取歌单中的歌曲列表
     */
    Result getPlaylistSongs(Long playlistId, Integer pageNum, Integer pageSize);

    /**
     * 批量获取歌单详情
     */
    Result getPlaylistsByIds(List<Long> ids);

    /**
     * 获取歌单中的歌曲数量
     */
    Result getPlaylistSongCount(Long playlistId);

    /**
     * 获取热门歌单（按创建时间倒序）
     */
    Result getHotPlaylists(Integer limit);

    /**
     * 获取最新歌单
     */
    Result getNewPlaylists(Integer limit);

    /**
     * 随机推荐歌单
     */
    Result getRandomPlaylists(Integer limit);

    /**
     * 分页获取歌单列表（所有公开歌单）
     */
    Result getPlaylistPage(Integer pageNum, Integer pageSize);
}
