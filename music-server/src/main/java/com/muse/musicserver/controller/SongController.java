package com.muse.musicserver.controller;

import com.muse.commonbase.result.Result;
import com.muse.musicserver.dto.AddSongRequest;
import com.muse.musicserver.dto.SongQueryDTO;
import com.muse.commonbase.domain.Song;
import com.muse.musicserver.service.SongService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 歌曲控制器
 */
@RestController
@RequestMapping("/song")
public class SongController {

    @Resource
    private SongService songService;

    /**
     * 添加歌曲
     */
    @PostMapping("/add")
    public Result addSong(@Valid @RequestBody AddSongRequest req) {
        return songService.addSong(req);
    }

    /**
     * 删除歌曲
     */
    @DeleteMapping("/delete")
    public Result deleteSong(@RequestParam("id") Long id) {
        return songService.deleteSong(id);
    }

    /**
     * 批量删除歌曲
     */
    @PostMapping("/batchDelete")
    public Result batchDeleteSongs(@RequestBody List<Long> ids) {
        return songService.batchDeleteSongs(ids);
    }

    /**
     * 更新歌曲
     */
    @PostMapping("/update")
    public Result updateSong(@RequestBody Song song) {
        return songService.updateSong(song);
    }

    /**
     * 根据ID查询歌曲
     */
    @GetMapping("/getById")
    public Result getSongById(@RequestParam("id") Long id) {
        return songService.getSongById(id);
    }

    /**
     * 分页查询歌曲（支持按歌曲名称筛选）
     */
    @GetMapping("/getPage")
    public Result getSongPage(SongQueryDTO queryDTO) {
        return songService.getSongPage(queryDTO);
    }

    /**
     * 随机获取歌曲列表
     */
    @GetMapping("/getRandSongPage")
    public Result getRandSongPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        return songService.getRandSongPage(pageNum, pageSize);
    }

    /**
     * 根据专辑ID查询歌曲列表
     */
    @GetMapping("/getByAlbumId")
    public Result getSongsByAlbumId(@RequestParam("albumId") Long albumId) {
        return songService.getSongsByAlbumId(albumId);
    }

    /**
     * 根据歌单ID查询歌曲列表
     */
    @GetMapping("/getByPlaylistId")
    public Result getSongsByPlaylistId(@RequestParam("playlistId") Long playlistId) {
        return songService.getSongsByPlaylistId(playlistId);
    }


    /**
     * 根据歌手ID查询歌曲列表
     */
    @GetMapping("/getBySingerId")
    public Result getSongsBySingerId(@RequestParam("singerId") Long singerId) {
        return songService.getSongsBySingerId(singerId);
    }


    /**
     * openfeign 批量查询歌曲
     * @param ids
     * @return
     */
    @GetMapping("/getByIds")
    public Result getSongsByIds(@RequestParam("ids") List<Long> ids) {


        // 方式1：循环查询（简单但效率低）
//        List<SongVO> songs = ids.stream()
//                .map(id -> songService.getSongById(id))
//                .filter(result -> result.getCode() == 0)
//                .map(result -> (SongVO) result.getData())
//                .collect(Collectors.toList());

        // 方式2：直接通过 Mapper 批量查询（推荐，效率高）
        // List<SongVO> songs = songMapper.selectBatchIds(ids);

        return songService.getSongsByIds(ids);
    }
}
