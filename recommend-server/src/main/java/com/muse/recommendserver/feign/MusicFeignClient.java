package com.muse.recommendserver.feign;

import com.muse.commonbase.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * 音乐服务 Feign 客户端
 */
@FeignClient(name = "music-server")
public interface MusicFeignClient {

    /**
     * 批量查询歌曲
     *
     * @param ids 歌曲ID列表
     * @return 歌曲列表
     */
    @GetMapping("/song/getByIds")
    Result<List<Map<String, Object>>> getSongsByIds(@RequestParam("ids") List<Long> ids);

    /**
     * 获取用户歌单列表
     */
    @GetMapping("/playlist/myPlaylists")
    Result<Map<String, Object>> getUserPlaylists(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize);

    /**
     * 批量获取歌单详情
     */
    @GetMapping("/playlist/getByIds")
    Result<List<Map<String, Object>>> getPlaylistsByIds(@RequestParam("ids") List<Long> ids);

    /**
     * 获取歌单中的歌曲数量
     */
    @GetMapping("/playlist/songCount/{playlistId}")
    Result<Integer> getPlaylistSongCount(@RequestParam("playlistId") Long playlistId);

    /**
     * 获取热门歌单
     */
    @GetMapping("/playlist/hot")
    Result<List<Map<String, Object>>> getHotPlaylists(@RequestParam(defaultValue = "10") Integer limit);

    /**
     * 获取最新歌单
     */
    @GetMapping("/playlist/new")
    Result<List<Map<String, Object>>> getNewPlaylists(@RequestParam(defaultValue = "10") Integer limit);

    /**
     * 随机推荐歌单
     */
    @GetMapping("/playlist/random")
    Result<List<Map<String, Object>>> getRandomPlaylists(@RequestParam(defaultValue = "10") Integer limit);
}
