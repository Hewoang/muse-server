package com.muse.recommendserver.service;

import com.muse.commonbase.result.Result;
import org.springframework.stereotype.Service;

@Service
public interface RecommendationService {

    /**
     * 基于协同过滤的个性化推荐
     * @param limit 推荐数量
     * @return 推荐歌曲列表
     */
    Result getPersonalizedRecommendation(Integer limit);

    /**
     * 热门推荐（冷启动方案）
     * @param limit 推荐数量
     * @return 热门歌曲列表
     */
    Result getPopularSongs(Integer limit);

    /**
     * 个性化歌单推荐（基于算法）
     * @param limit 推荐数量
     * @return 推荐歌单列表
     */
    Result getPersonalizedPlaylistRecommend(Integer limit);
}
