package com.muse.musicserver.controller;

import com.muse.commonbase.result.Result;
import com.muse.musicserver.entity.Genres;
import com.muse.musicserver.service.GenresService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 曲风控制器
 */
@RestController
@RequestMapping("/genres")
public class GenresController {

    @Resource
    private GenresService genresService;

    /**
     * 添加曲风
     */
    @PostMapping("/add")
    public Result addGenres(@RequestBody Genres genres) {
        return genresService.addGenres(genres);
    }

    /**
     * 删除曲风
     */
    @DeleteMapping("/delete")
    public Result deleteGenres(@RequestParam("id") Integer id) {
        return genresService.deleteGenres(id);
    }

    /**
     * 更新曲风
     */
    @PostMapping("/update")
    public Result updateGenres(@RequestBody Genres genres) {
        return genresService.updateGenres(genres);
    }

    /**
     * 批量删除曲风
     */
    @PostMapping("/batchDelete")
    public Result batchDeleteGenres(@RequestBody List<Integer> ids) {
        return genresService.batchDeleteGenres(ids);
    }

    /**
     * 根据ID查询曲风
     */
    @GetMapping("/getById")
    public Result getGenresById(@RequestParam("id") Integer id) {
        return genresService.getGenresById(id);
    }

    /**
     * 分页查询曲风
     */
    @GetMapping("/getPage")
    public Result getGenresPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return genresService.getGenresPage(pageNum, pageSize);
    }

    /**
     * 查询所有曲风
     */
    @GetMapping("/getAll")
    public Result getAllGenres() {
        return genresService.getAllGenres();
    }
}
