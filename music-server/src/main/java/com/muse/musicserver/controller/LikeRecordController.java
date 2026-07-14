package com.muse.musicserver.controller;

import com.muse.commonbase.result.Result;
import com.muse.musicserver.dto.LikeRequest;
import com.muse.musicserver.service.LikeRecordService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 点赞控制器
 */
@RestController
@RequestMapping("/like")
public class LikeRecordController {

    @Resource
    private LikeRecordService likeRecordService;

    /**
     * 点赞/取消点赞
     */
    @PostMapping("/toggle")
    public Result toggleLike(@RequestBody LikeRequest likeRequest) {
        System.out.println(likeRequest.getType()+"--"+ likeRequest.getTargetId());
        return likeRecordService.toggleLike(likeRequest);
    }



    /**
     * 获取用户点赞列表
     */
    @GetMapping("/myLikes")
    public Result getMyLikes(
            @RequestParam(value = "type", required = false) Integer type,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return likeRecordService.getUserLikes(type, pageNum, pageSize);
    }

    @GetMapping("/getLikes")
    public Result getLikes(@RequestParam(value = "type", required = false) Integer type){
        return likeRecordService.getLikes(type);
    }

    @GetMapping("/myLikedPlaylist")
    public Result getLikedPlaylist(@RequestParam(defaultValue = "1") Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer pageSize) {
        return likeRecordService.getLikedPlaylist(pageNum, pageSize);
    }
}
