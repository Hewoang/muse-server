package com.muse.musicserver.controller;

import com.muse.commonbase.result.Result;
import com.muse.musicserver.entity.Album;
import com.muse.musicserver.service.AlbumService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 专辑控制器
 */
@RestController
@RequestMapping("/album")
public class AlbumController {

    @Resource
    private AlbumService albumService;

    /**
     * 添加专辑
     */
    @PostMapping("/add")
    public Result addAlbum(@RequestBody Album album) {
        return albumService.addAlbum(album);
    }

    /**
     * 删除专辑
     */
    @DeleteMapping("/delete")
    public Result deleteAlbum(@RequestParam("id") Long id) {
        return albumService.deleteAlbum(id);
    }

    /**
     * 更新专辑
     */
    @PostMapping("/update")
    public Result updateAlbum(@RequestBody Album album) {
        return albumService.updateAlbum(album);
    }

    /**
     * 批量删除专辑
     */
    @PostMapping("/batchDelete")
    public Result batchDeleteAlbums(@RequestBody List<Long> ids) {
        return albumService.batchDeleteAlbums(ids);
    }

    /**
     * 根据ID查询专辑
     */
    @GetMapping("/getById")
    public Result getAlbumById(@RequestParam("id") Long id) {
        return albumService.getAlbumById(id);
    }

    /**
     * 分页查询专辑
     */
    @GetMapping("/getPage")
    public Result getAlbumPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String albumName) {
        return albumService.getAlbumPage(pageNum, pageSize, albumName);
    }

    /**
     * 查询所有专辑
     */
    @GetMapping("/getAll")
    public Result getAllAlbum() {
        return albumService.getAllAlbum();
    }

    /**
     * 随机查询指定数量的专辑（默认10个）
     */
    @GetMapping("/getRandom")
    public Result getRandomAlbums(
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        return albumService.getRandomAlbums(limit);
    }

    /**
     * 根据ID查询专辑详情（包含歌手信息）
     */
    @GetMapping("/getDetail")
    public Result getAlbumDetail(@RequestParam("id") Long id) {
        return albumService.getAlbumDetailById(id);
    }

    /**
     * 根据歌手ID查询专辑列表
     */
    @GetMapping("/getBySingerId")
    public Result getAlbumsBySingerId(@RequestParam("singerId") Long singerId) {
        return albumService.getAlbumsBySingerId(singerId);
    }
}
