package com.muse.recommendserver.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.muse.commonbase.domain.LikeRecord;
import com.muse.commonbase.domain.Song;
import com.muse.commonbase.result.Result;
import com.muse.commoncore.utils.AuthUtils;
import com.muse.recommendserver.feign.MusicFeignClient;
import com.muse.recommendserver.mapper.LikeRecordMapper;
import com.muse.recommendserver.mapper.SongMapper;
import com.muse.recommendserver.service.RecommendationService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RecommendationServiceImpl implements RecommendationService {

    @Resource
    private LikeRecordMapper likeRecordMapper;

    @Resource
    private SongMapper songMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private MusicFeignClient musicFeignClient;

    private static final String RECOMMEND_CACHE_KEY = "RECOMMEND:USER:";
    private static final String PLAYLIST_RECOMMEND_CACHE_KEY = "RECOMMEND:PLAYLIST:USER:";
    private static final long CACHE_EXPIRE_HOURS = 1;

    @Override
    public Result getPersonalizedRecommendation(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }

        Long currentUserId = AuthUtils.getLoginUser().getUserid();
        
        // 尝试从缓存获取
        String cacheKey = RECOMMEND_CACHE_KEY + currentUserId;
        String cached = stringRedisTemplate.opsForValue().get(cacheKey);
        if (cached != null && !cached.isEmpty()) {
            log.info("命中推荐缓存，用户ID: {}", currentUserId);
            return Result.success(JSONUtil.toList(cached, Map.class));
        }

        // Step 1: 获取当前用户点赞的歌曲
        List<LikeRecord> userLikes = likeRecordMapper.selectList(
            new LambdaQueryWrapper<LikeRecord>()
                .eq(LikeRecord::getUserId, currentUserId)
                .eq(LikeRecord::getType, 0) // 0-歌曲
                .eq(LikeRecord::getStatus, 1) // 有效点赞
        );

        if (userLikes.isEmpty()) {
            log.warn("用户 {} 没有点赞记录，返回热门歌曲", currentUserId);
            return getPopularSongs(limit);
        }

        Set<Long> likedSongIds = userLikes.stream()
            .map(LikeRecord::getTargetId)
            .collect(Collectors.toSet());

        log.info("用户 {} 点赞了 {} 首歌曲", currentUserId, likedSongIds.size());

        // Step 2: 找到也点赞了这些歌曲的其他用户
        Map<Long, Integer> similarUserScores = new HashMap<>();
        
        for (Long songId : likedSongIds) {
            List<LikeRecord> songLikes = likeRecordMapper.selectList(
                new LambdaQueryWrapper<LikeRecord>()
                    .eq(LikeRecord::getTargetId, songId)
                    .eq(LikeRecord::getType, 0)
                    .eq(LikeRecord::getStatus, 1)
                    .ne(LikeRecord::getUserId, currentUserId) // 排除自己
            );

            for (LikeRecord like : songLikes) {
                similarUserScores.merge(like.getUserId(), 1, Integer::sum);
            }
        }

        if (similarUserScores.isEmpty()) {
            log.warn("没有找到相似用户，返回热门歌曲");
            return getPopularSongs(limit);
        }

        // Step 3: 取相似度最高的前20个用户
        List<Map.Entry<Long, Integer>> topSimilarUsers = similarUserScores.entrySet().stream()
            .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
            .limit(20)
            .toList();

        log.info("找到 {} 个相似用户", topSimilarUsers.size());

        // Step 4: 统计这些用户点赞的歌曲（排除用户已点赞的）
        Map<Long, Integer> recommendSongScores = new HashMap<>();
        
        for (Map.Entry<Long, Integer> entry : topSimilarUsers) {
            Long similarUserId = entry.getKey();
            
            List<LikeRecord> similarUserLikes = likeRecordMapper.selectList(
                new LambdaQueryWrapper<LikeRecord>()
                    .eq(LikeRecord::getUserId, similarUserId)
                    .eq(LikeRecord::getType, 0)
                    .eq(LikeRecord::getStatus, 1)
            );

            for (LikeRecord like : similarUserLikes) {
                Long songId = like.getTargetId();
                // 排除用户已经点赞的歌曲
                if (!likedSongIds.contains(songId)) {
                    recommendSongScores.merge(songId, entry.getValue(), Integer::sum);
                }
            }
        }

        if (recommendSongScores.isEmpty()) {
            log.warn("没有可推荐的歌曲，返回热门歌曲");
            return getPopularSongs(limit);
        }

        // Step 5: 按得分排序，取Top N
        List<Long> recommendedSongIds = recommendSongScores.entrySet().stream()
            .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
            .limit(limit)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());

        // Step 6: 构建返回结果（包含歌曲ID和推荐得分）
//        List<Map<String, Object>> result = recommendedSongIds.stream()
//            .map(id -> {
//                Map<String, Object> map = new HashMap<>();
//                map.put("songId", id);
//                map.put("score", recommendSongScores.get(id));
//                return map;
//            })
//            .collect(Collectors.toList());
        if (recommendedSongIds.size()<limit){

            List<Long> excludeIds = new ArrayList<>(recommendedSongIds);
            excludeIds.addAll(likedSongIds);

            List<Long> longs = songMapper.selectTopSongsByIds(excludeIds, (limit - recommendedSongIds.size()));
            recommendedSongIds.addAll(longs);
        }

        try {
            Result<List<Map<String, Object>>> songsResult = musicFeignClient.getSongsByIds(recommendedSongIds);

            List<Map<String, Object>> songsData = songsResult.getData();

            // 存入缓存
            stringRedisTemplate.opsForValue().set(
                    cacheKey,
                    JSONUtil.toJsonStr(songsData),
                    CACHE_EXPIRE_HOURS,
                    TimeUnit.HOURS
            );

            log.info("为用户 {} 推荐了 {} 首歌曲", currentUserId, songsData.size());
            return Result.success(songsData);
        }catch (Exception e){

            log.error("调用 music-server 异常", e);
            return Result.error(e.getMessage());
        }
    }

    @Override
    public Result getPopularSongs(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }

        // Step 2: 按点赞数排序，取Top N的歌曲ID
        List<Long> popularSongIds = likeRecordMapper.selectObjs(new QueryWrapper<LikeRecord>()
                        .select("targetid")
                        .eq("type", 0 )
                        .eq("status", 1)
                        .groupBy("targetid")
                        .orderByDesc("COUNT(targetid)")
                        .last("LIMIT " + limit)
                ).stream()   // 将结果转换为Long
                .map(obj -> (Long) obj)
                .toList();

        // Step 3: 通过 Feign 调用 music-server 获取歌曲详情
        try {
            Result<List<Map<String, Object>>> songsResult = musicFeignClient.getSongsByIds(popularSongIds);

            if (songsResult.getCode() != 0 || songsResult.getData() == null) {
                log.error("调用 music-server 失败: {}", songsResult.getMessage());
                return Result.error("获取歌曲信息失败");
            }

            List<Map<String, Object>> songDetails = songsResult.getData();

            log.info("返回热门推荐 {} 首歌曲", songDetails.size());
            return Result.success(songDetails);

        } catch (Exception e) {
            log.error("调用 music-server 异常", e);
            // 降级处理：只返回歌曲ID和点赞数

            return Result.error(e.getMessage());
        }
    }

    @Override
    public Result getPersonalizedPlaylistRecommend(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
    
        Long currentUserId = AuthUtils.getLoginUser().getUserid();
            
        // 1. 尝试从缓存获取（提升性能，避免频繁调用下游）
        String cacheKey = PLAYLIST_RECOMMEND_CACHE_KEY + currentUserId;
        String cached = stringRedisTemplate.opsForValue().get(cacheKey);
        if (cached != null && !cached.isEmpty()) {
            log.info("命中用户 {} 的歌单推荐缓存", currentUserId);
            return Result.success(JSONUtil.toList(cached, Map.class));
        }
    
        try {
            // 2. 调用 music-server 获取随机歌单作为基础推荐
            Result<List<Map<String, Object>>> result = musicFeignClient.getRandomPlaylists(limit);
    
            if (result.getCode() == 0 && result.getData() != null) {
                List<Map<String, Object>> playlists = result.getData();
                    
                // 3. 存入缓存，过期时间设为 1 小时
                stringRedisTemplate.opsForValue().set(
                        cacheKey, 
                        JSONUtil.toJsonStr(playlists), 
                        CACHE_EXPIRE_HOURS, 
                        TimeUnit.HOURS
                );
                    
                log.info("为用户 {} 推荐了 {} 个随机歌单", currentUserId, playlists.size());
                return Result.success(playlists);
            } else {
                log.warn("调用 music-server 获取随机歌单失败: {}", result.getMessage());
                return Result.error("获取推荐失败");
            }
    
        } catch (Exception e) {
            log.error("推荐服务调用异常", e);
            return Result.error("推荐服务暂时不可用");
        }
    }


//    private List<Long> getTopSongIds(Integer limit) {

        // 统计每首歌的点赞数
//        List<LikeRecord> allLikes = likeRecordMapper.selectList(
//                new LambdaQueryWrapper<LikeRecord>()
//                        .eq(LikeRecord::getType, 0)
//                        .eq(LikeRecord::getStatus, 1)
//        );
//
//        Map<Long, Long> songLikeCounts = allLikes.stream()
//                .collect(Collectors.groupingBy(LikeRecord::getTargetId, Collectors.counting()));

//        List<Map<String, Object>> popularSongs = songLikeCounts.entrySet().stream()
//            .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
//            .limit(limit)
//            .map(entry -> {
//                Map<String, Object> map = new HashMap<>();
//                map.put("songId", entry.getKey());
//                map.put("likeCount", entry.getValue());
//                return map;
//            })
//            .collect(Collectors.toList());

        // Step 2: 按点赞数排序，取Top N的歌曲ID
//        songLikeCounts.entrySet().stream()
//                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
//                .limit(limit)
//                .map(Map.Entry::getKey)
//                .collect(Collectors.toList());

//        return likeRecordMapper.selectObjs(new QueryWrapper<LikeRecord>()
//                .select("targetid")
//                .eq("type", 0 )
//                .eq("status", 1)
//                .groupBy("targetid")
//                .orderByDesc("COUNT(targetid)")
//                .last("LIMIT " + limit)
//                ).stream()   // 将结果转换为Long
//                .map(obj -> (Long) obj)
//                .toList();
//
//    }
}
