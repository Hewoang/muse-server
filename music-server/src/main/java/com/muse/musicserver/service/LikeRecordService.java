package com.muse.musicserver.service;

import com.muse.commonbase.result.Result;
import com.muse.musicserver.dto.LikeRequest;

public interface LikeRecordService {

    /**
     * 点赞/取消点赞（切换状态）
     */
    Result toggleLike(LikeRequest likeRequest);

    /**
     * 获取用户点赞列表
     */
    Result getUserLikes(Integer type, Integer pageNum, Integer pageSize);


    Result getLikes(Integer type);

    /**
     * 获取用户点赞的歌单列表
     */
    Result getLikedPlaylist(Integer pageNum, Integer pageSize);
}
