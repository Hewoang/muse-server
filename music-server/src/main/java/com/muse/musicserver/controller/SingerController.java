package com.muse.musicserver.controller;

import com.muse.commonbase.result.Result;
import com.muse.musicserver.entity.Singer;
import com.muse.musicserver.service.SingerService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 歌手控制器
 */
@RestController
@RequestMapping("/singer")
public class SingerController {

    @Resource
    private SingerService singerService;

    /**
     * 添加歌手
     */
    @PostMapping("/add")
    public Result addSinger(@RequestBody Singer singer) {
        return singerService.addSinger(singer);
    }

    /**
     * 删除歌手
     */
    @DeleteMapping("/delete")
    public Result deleteSinger(@RequestParam("id") Long id) {
        return singerService.deleteSinger(id);
    }

    /**
     * 批量删除歌手
     */
    @PostMapping("/batchDelete")
    public Result batchDeleteSingers(@RequestBody List<Long> ids) {
        return singerService.batchDeleteSingers(ids);
    }

    /**
     * 更新歌手
     */
    @PostMapping("/update")
    public Result updateSinger(@RequestBody Singer singer) {
        return singerService.updateSinger(singer);
    }

    /**
     * 根据ID查询歌手
     */
    @GetMapping("/getById")
    public Result getSingerById(@RequestParam("id") Long id) {
        return singerService.getSingerById(id);
    }

    /**
     * 分页查询歌手
     */
    @GetMapping("/getPage")
    public Result getSingerPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name) {
        return singerService.getSingerPage(pageNum, pageSize, name);
    }

    /**
     * 查询所有歌手
     */
    @GetMapping("/getAll")
    public Result getAllSinger() {
        return singerService.getAllSinger();
    }
}
