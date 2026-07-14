package com.muse.recommendserver.controller;

import com.muse.commonbase.result.Result;
import com.muse.recommendserver.service.RecommendationService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/recommend")
public class RecommendationController {

    @Resource
    private RecommendationService recommendationService;


    /**
     * 基于协同过滤的个性化推荐
     * @param limit 推荐数量，默认10
     * @return 推荐歌曲列表
     */
    @GetMapping("/personalized")
    public Result getPersonalizedRecommendation(
            @RequestParam(defaultValue = "10") Integer limit) {
        return recommendationService.getPersonalizedRecommendation(limit);
    }

    /**
     * 热门推荐（冷启动）
     * @param limit 推荐数量，默认10
     * @return 热门歌曲列表
     */
    @GetMapping("/popular")
    public Result getPopularSongs(
            @RequestParam(defaultValue = "10") Integer limit) {
        return recommendationService.getPopularSongs(limit);
    }



    /**
     * 个性化歌单推荐（基于算法）
     * @param limit 推荐数量，默认10
     * @return 推荐歌单列表
     */
    @GetMapping("/playlist/personalized")
    public Result getPersonalizedPlaylistRecommend(
            @RequestParam(defaultValue = "10") Integer limit) {
        return recommendationService.getPersonalizedPlaylistRecommend(limit);
    }
}
