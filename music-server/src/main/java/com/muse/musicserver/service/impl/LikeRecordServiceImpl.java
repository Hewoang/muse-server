package com.muse.musicserver.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muse.commonbase.result.Result;
import com.muse.commoncore.utils.AuthUtils;
import com.muse.musicserver.dto.LikeRequest;
import com.muse.commonbase.domain.LikeRecord;
import com.muse.musicserver.entity.Playlist;
import com.muse.musicserver.mapper.LikeRecordMapper;
import com.muse.musicserver.service.LikeRecordService;
import com.muse.musicserver.vo.SongVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LikeRecordServiceImpl implements LikeRecordService {

    @Resource
    private LikeRecordMapper likeRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result toggleLike(LikeRequest likeRequest) {
        if (ObjectUtil.isNull(likeRequest.getTargetId()) || ObjectUtil.isNull(likeRequest.getType())) {
            return Result.error("参数错误");
        }

        Long userId = AuthUtils.getLoginUser().getUserid();
        Long targetId = likeRequest.getTargetId();
        Integer type = likeRequest.getType();

        // 查询是否已点赞
//        Long count = likeRecordMapper.isLiked(userId, targetId, type);
//        Long count = likeRecordMapper.selectCount(new LambdaQueryWrapper<LikeRecord>()
//                .eq(LikeRecord::getUserId, userId)
//                .eq(LikeRecord::getTargetId, targetId)
//                .eq(LikeRecord::getType, type)
//                .eq(LikeRecord::getStatus, 1));
        LikeRecord like1 = likeRecordMapper.selectOne(new LambdaQueryWrapper<LikeRecord>()
                .eq(LikeRecord::getUserId, userId)
                .eq(LikeRecord::getTargetId, targetId)
                .eq(LikeRecord::getType, type));

        if (ObjectUtil.isNotNull(like1)) {
            // 已点赞，取消点赞（更新状态为0）
//            Long likeId = likeRecordMapper.getLastLikeId(userId, targetId, type);
            if (like1.getStatus()>0) {
                like1.setStatus(0);
                likeRecordMapper.updateById(like1);
                return Result.success("取消点赞成功");
            }else {
                like1.setStatus(1);
                likeRecordMapper.updateById(like1);
                return Result.success("点赞成功");
            }
        } else {
            // 未点赞，添加点赞
            LikeRecord like = new LikeRecord();
            like.setUserId(userId);
            like.setTargetId(targetId);
            like.setType(type);
            like.setStatus(1);
            likeRecordMapper.insert(like);
            return Result.success("点赞成功");
        }
    }

    @Override
    public Result getUserLikes(Integer type, Integer pageNum, Integer pageSize) {
        Long userId = AuthUtils.getLoginUser().getUserid();
        
        // 设置默认值
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        
        Page<SongVO> page = new Page<>(pageNum, pageSize);
        IPage<SongVO> resultPage = likeRecordMapper.getUserLikedSongs(page, userId, type);

        return Result.success(resultPage);
    }

    @Override
    public Result getLikes(Integer type) {
        Long userId = AuthUtils.getLoginUser().getUserid();

        List<Long> targeids = likeRecordMapper.selectObjs(new LambdaQueryWrapper<LikeRecord>()
                .eq(LikeRecord::getUserId, userId)
                .eq(LikeRecord::getType, type)
                .eq(LikeRecord::getStatus, 1)
                .select(LikeRecord::getTargetId));

        return Result.success(targeids);
    }

    @Override
    public Result getLikedPlaylist(Integer pageNum, Integer pageSize) {
        Long userId = AuthUtils.getLoginUser().getUserid();

        // 设置默认值
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }

        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        
        Page<Playlist> page = new Page<>(pageNum, pageSize);
        IPage<Playlist> resultPage = likeRecordMapper.getUserLikedPlaylists(page, userId);

        return Result.success(resultPage);
    }
}
