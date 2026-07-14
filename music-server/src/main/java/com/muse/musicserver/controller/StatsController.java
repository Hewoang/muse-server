package com.muse.musicserver.controller;

import com.muse.commonbase.result.Result;
import com.muse.musicserver.dto.*;
import com.muse.musicserver.service.StatsService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/stats")
public class StatsController {

    @Resource
    private StatsService statsService;

    @GetMapping("/overview")
    public Result<StatsOverview> overview() {
        StatsOverview result = statsService.getOverview();
        return Result.success(result);
    }

    @GetMapping("/topSongs")
    public Result<List<TopSongItem>> topSongs(
            @RequestParam(defaultValue = "10") int limit) {
        List<TopSongItem> result = statsService.getTopSongs(limit);
        return Result.success(result);
    }

    @GetMapping("/genreDistribution")
    public Result<List<GenreDistributionItem>> genreDistribution() {
        List<GenreDistributionItem> result = statsService.getGenreDistribution();
        return Result.success(result);
    }

    @GetMapping("/topSingers")
    public Result<List<TopSingerItem>> topSingers(
            @RequestParam(defaultValue = "10") int limit) {
        List<TopSingerItem> result = statsService.getTopSingers(limit);
        return Result.success(result);
    }
}
