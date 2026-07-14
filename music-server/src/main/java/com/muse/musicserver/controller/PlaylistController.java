package com.muse.musicserver.controller;

import com.muse.commonbase.result.Result;
import com.muse.musicserver.entity.Playlist;
import com.muse.musicserver.service.PlaylistService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 歌单控制器
 */
@RestController
@RequestMapping("/playlist")
public class PlaylistController {

    @Resource
    private PlaylistService playlistService;

    /**
     * 创建歌单
     */
    @PostMapping("/create")
    public Result createPlaylist(@RequestBody Playlist playlist) {
        return playlistService.createPlaylist(playlist);
    }

    /**
     * 更新歌单
     */
    @PostMapping("/update")
    public Result updatePlaylist(@RequestBody Playlist playlist) {
        return playlistService.updatePlaylist(playlist);
    }

    /**
     * 删除歌单
     */
    @DeleteMapping("/delete/{playlistId}")
    public Result deletePlaylist(@PathVariable Long playlistId) {
        return playlistService.deletePlaylist(playlistId);
    }

    /**
     * 获取用户创建的歌单列表
     */
    @GetMapping("/myPlaylists")
    public Result getMyPlaylists(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return playlistService.getUserPlaylists(pageNum, pageSize);
    }

    /**
     * 获取歌单详情
     */
    @GetMapping("/getDetail")
    public Result getPlaylistDetail(@RequestParam("id") Long playlistId) {
        return playlistService.getPlaylistDetail(playlistId);
    }

    /**
     * 向歌单添加歌曲
     */
    @PostMapping("/addSong")
    public Result addSongToPlaylist(
            @RequestParam Long playlistId,
            @RequestParam Long songId) {
        return playlistService.addSongToPlaylist(playlistId, songId);
    }

    /**
     * 批量向歌单添加歌曲
     */
    @PostMapping("/addSongs")
    public Result addSongsToPlaylist(
            @RequestParam Long playlistId,
            @RequestBody Long[] songIds) {
        return playlistService.addSongsToPlaylist(playlistId, songIds);
    }

    /**
     * 从歌单移除歌曲
     */
    @DeleteMapping("/removeSong")
    public Result removeSongFromPlaylist(
            @RequestParam Long playlistId,
            @RequestParam Long songId) {
        return playlistService.removeSongFromPlaylist(playlistId, songId);
    }

    /**
     * 获取歌单中的歌曲列表
     */
    @GetMapping("/songs/{playlistId}")
    public Result getPlaylistSongs(
            @PathVariable Long playlistId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return playlistService.getPlaylistSongs(playlistId, pageNum, pageSize);
    }

    /**
     * 批量获取歌单详情
     */
    @GetMapping("/getByIds")
    public Result getPlaylistsByIds(@RequestParam("ids") List<Long> ids) {
        return playlistService.getPlaylistsByIds(ids);
    }

    /**
     * 获取歌单中的歌曲数量
     */
    @GetMapping("/songCount/{playlistId}")
    public Result getPlaylistSongCount(@PathVariable Long playlistId) {
        return playlistService.getPlaylistSongCount(playlistId);
    }

    /**
     * 获取热门歌单
     */
    @GetMapping("/hot")
    public Result getHotPlaylists(@RequestParam(defaultValue = "10") Integer limit) {
        return playlistService.getHotPlaylists(limit);
    }

    /**
     * 获取最新歌单
     */
    @GetMapping("/new")
    public Result getNewPlaylists(@RequestParam(defaultValue = "10") Integer limit) {
        return playlistService.getNewPlaylists(limit);
    }

    /**
     * 随机推荐歌单
     */
    @GetMapping("/random")
    public Result getRandomPlaylists(@RequestParam(defaultValue = "10") Integer limit) {
        return playlistService.getRandomPlaylists(limit);
    }

    /**
     * 获取歌单分页（所有公开歌单）
     */
    @GetMapping("/getPage")
    public Result getPlaylistPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return playlistService.getPlaylistPage(pageNum, pageSize);
    }
}
