package com.muse.musicserver.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.muse.commonbase.result.Result;
import com.muse.commoncore.utils.AuthUtils;
import com.muse.commoncore.utils.MinioUtils;
import com.muse.musicserver.entity.Playlist;
import com.muse.musicserver.entity.PlaylistSong;
import com.muse.musicserver.mapper.PlaylistMapper;
import com.muse.musicserver.mapper.PlaylistSongMapper;
import com.muse.musicserver.service.PlaylistService;
import com.muse.musicserver.service.PlaylistSongService;
import com.muse.musicserver.service.SearchService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 歌单 Service 实现类
 */
@Service
@Slf4j
public class PlaylistServiceImpl extends ServiceImpl<PlaylistMapper, Playlist> implements PlaylistService {

    @Resource
    private PlaylistMapper playlistMapper;

    @Resource
    private PlaylistSongMapper playlistSongMapper;

    @Resource
    private PlaylistSongService playlistSongService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private SearchService searchService;

    @Resource
    private MinioUtils minioUtils;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result createPlaylist(Playlist playlist) {
        Long userId = AuthUtils.getLoginUser().getUserid();
        playlist.setUserId(userId);
        playlist.setStatus(1);
        try {
            boolean success = this.save(playlist);
            if (success) {
                searchService.syncPlaylistToES(playlist.getId());
                return Result.success("创建歌单成功", playlist);
            }
            return Result.error("创建歌单失败");
        } catch (Exception e) {
            deleteUploadedFiles(playlist);
            throw e;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updatePlaylist(Playlist playlist) {
        if (ObjectUtil.isNull(playlist.getId())) {
            return Result.error("歌单ID不能为空");
        }
        
        // 验证歌单是否属于当前用户
        Playlist existingPlaylist = this.getById(playlist.getId());
        if (ObjectUtil.isNull(existingPlaylist)) {
            return Result.error("歌单不存在");
        }
        
        Long userId = AuthUtils.getLoginUser().getUserid();
        if (!existingPlaylist.getUserId().equals(userId)) {
            return Result.error("无权修改该歌单");
        }
        
        String oldCover = existingPlaylist.getCover();
        
        try {
            boolean success = this.updateById(playlist);
            if (success) {
                if (oldCover != null && !oldCover.isEmpty()
                        && playlist.getCover() != null && !playlist.getCover().isEmpty()
                        && !oldCover.equals(playlist.getCover())) {
                    deleteUploadedFile(oldCover);
                }
                searchService.syncPlaylistToES(playlist.getId());
                return Result.success("更新歌单成功");
            }
            return Result.error("更新歌单失败");
        } catch (Exception e) {
            deleteUploadedFiles(playlist);
            throw e;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deletePlaylist(Long playlistId) {
        if (ObjectUtil.isNull(playlistId)) {
            return Result.error("歌单ID不能为空");
        }
        
        // 验证歌单是否属于当前用户
        Playlist existingPlaylist = this.getById(playlistId);
        if (ObjectUtil.isNull(existingPlaylist)) {
            return Result.error("歌单不存在");
        }
        
        Long userId = AuthUtils.getLoginUser().getUserid();
        if (!existingPlaylist.getUserId().equals(userId)) {
            return Result.error("无权删除该歌单");
        }
        
        // 删除歌单关联的歌曲记录
        playlistSongService.remove(new LambdaQueryWrapper<PlaylistSong>()
                .eq(PlaylistSong::getPlaylistId, playlistId));
        
        // 删除歌单
        boolean success = this.removeById(playlistId);
        if (success) {
            // 清理 MinIO 封面文件
            if (existingPlaylist.getCover() != null) {
                try {
                    minioUtils.deleteFile(existingPlaylist.getCover());
                    log.info("歌单封面已删除: {}", existingPlaylist.getCover());
                } catch (Exception e) {
                    log.error("歌单封面删除失败: {}, 路径: {}", e.getMessage(), existingPlaylist.getCover());
                }
            }
            searchService.deletePlaylistFromES(playlistId);
            return Result.success("删除歌单成功");
        }
        return Result.error("删除歌单失败");
    }

    @Override
    public Result getUserPlaylists(Integer pageNum, Integer pageSize) {
        Long userId = AuthUtils.getLoginUser().getUserid();
        
        // 设置默认值
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        
        Page<Playlist> page = new Page<>(pageNum, pageSize);
        IPage<Playlist> resultPage = this.page(page, new LambdaQueryWrapper<Playlist>()
                .eq(Playlist::getUserId, userId)
                .orderByDesc(Playlist::getCreateTime));
        
        return Result.success(resultPage);
    }

    @Override
    public Result getPlaylistDetail(Long playlistId) {
        if (ObjectUtil.isNull(playlistId)) {
            return Result.error("歌单ID不能为空");
        }
        
//        Playlist playlist = this.getById(playlistId);
        Playlist playlist = playlistMapper.selectById(playlistId);
        if (ObjectUtil.isNull(playlist)) {
            return Result.error("歌单不存在");
        }
        
        return Result.success(playlist);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result addSongToPlaylist(Long playlistId, Long songId) {
        if (ObjectUtil.isNull(playlistId) || ObjectUtil.isNull(songId)) {
            return Result.error("参数错误");
        }
        
        // 验证歌单是否存在且属于当前用户
        Playlist playlist = this.getById(playlistId);
        if (ObjectUtil.isNull(playlist)) {
            return Result.error("歌单不存在");
        }
        
        Long userId = AuthUtils.getLoginUser().getUserid();
        if (!playlist.getUserId().equals(userId)) {
            return Result.error("无权操作该歌单");
        }
        
        // 检查歌曲是否已在歌单中
        Long count = playlistSongMapper.selectCount(new LambdaQueryWrapper<PlaylistSong>()
                .eq(PlaylistSong::getPlaylistId, playlistId)
                .eq(PlaylistSong::getSongId, songId));
        
        if (count > 0) {
            return Result.error("歌曲已在歌单中");
        }
        
        // 添加歌曲到歌单
        PlaylistSong playlistSong = new PlaylistSong();
        playlistSong.setPlaylistId(playlistId);
        playlistSong.setSongId(songId);
        boolean success = playlistSongMapper.insert(playlistSong) > 0;
        
        if (success) {
            searchService.syncPlaylistToES(playlistId);
            return Result.success("添加歌曲成功");
        }
        return Result.error("添加歌曲失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result addSongsToPlaylist(Long playlistId, Long[] songIds) {
        if (ObjectUtil.isNull(playlistId) || ObjectUtil.isEmpty(songIds)) {
            return Result.error("参数错误");
        }
        
        // 验证歌单是否存在且属于当前用户
        Playlist playlist = this.getById(playlistId);
        if (ObjectUtil.isNull(playlist)) {
            return Result.error("歌单不存在");
        }
        
        Long userId = AuthUtils.getLoginUser().getUserid();
        if (!playlist.getUserId().equals(userId)) {
            return Result.error("无权操作该歌单");
        }
        
        int successCount = 0;
        for (Long songId : songIds) {
            // 检查歌曲是否已在歌单中
            Long count = playlistSongMapper.selectCount(new LambdaQueryWrapper<PlaylistSong>()
                    .eq(PlaylistSong::getPlaylistId, playlistId)
                    .eq(PlaylistSong::getSongId, songId));
            
            if (count == 0) {
                PlaylistSong playlistSong = new PlaylistSong();
                playlistSong.setPlaylistId(playlistId);
                playlistSong.setSongId(songId);
                if (playlistSongMapper.insert(playlistSong) > 0) {
                    successCount++;
                }
            }
        }
        
        if (successCount > 0) {
            searchService.syncPlaylistToES(playlistId);
        }
        return Result.success("成功添加 " + successCount + " 首歌曲");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result removeSongFromPlaylist(Long playlistId, Long songId) {
        if (ObjectUtil.isNull(playlistId) || ObjectUtil.isNull(songId)) {
            return Result.error("参数错误");
        }
        
        // 验证歌单是否存在且属于当前用户
        Playlist playlist = this.getById(playlistId);
        if (ObjectUtil.isNull(playlist)) {
            return Result.error("歌单不存在");
        }
        
        Long userId = AuthUtils.getLoginUser().getUserid();
        if (!playlist.getUserId().equals(userId)) {
            return Result.error("无权操作该歌单");
        }
        
        // 删除关联记录
        boolean success = playlistSongService.remove(new LambdaQueryWrapper<PlaylistSong>()
                .eq(PlaylistSong::getPlaylistId, playlistId)
                .eq(PlaylistSong::getSongId, songId));
        
        if (success) {
            searchService.syncPlaylistToES(playlistId);
            return Result.success("移除歌曲成功");
        }
        return Result.error("移除歌曲失败");
    }

    @Override
    public Result getPlaylistSongs(Long playlistId, Integer pageNum, Integer pageSize) {
        if (ObjectUtil.isNull(playlistId)) {
            return Result.error("歌单ID不能为空");
        }
        
        // 设置默认值
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        
        // 获取关联的歌曲ID列表
        Page<PlaylistSong> page = new Page<>(pageNum, pageSize);
        IPage<PlaylistSong> playlistSongPage = playlistSongMapper.selectPage(page, 
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, playlistId)
                        .orderByAsc(PlaylistSong::getId));
        
        return Result.success(playlistSongPage);
    }

    @Override
    public Result getPlaylistsByIds(List<Long> ids) {
        if (ObjectUtil.isEmpty(ids)) {
            return Result.success(new ArrayList<>());
        }
        
        List<Playlist> playlists = this.listByIds(ids);
        return Result.success(playlists);
    }

    @Override
    public Result getPlaylistSongCount(Long playlistId) {
        if (ObjectUtil.isNull(playlistId)) {
            return Result.error("歌单ID不能为空");
        }
        
        Long count = playlistSongMapper.selectCount(new LambdaQueryWrapper<PlaylistSong>()
                .eq(PlaylistSong::getPlaylistId, playlistId));
        
        return Result.success(count.intValue());
    }

    @Override
    public Result getHotPlaylists(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        
        // 尝试从缓存获取
        String cacheKey = "PLAYLIST_HOT:" + limit;
        String cached = stringRedisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return Result.success(cn.hutool.json.JSONUtil.toList(cached, Map.class));
        }

        // 查询热门歌单：这里暂时按创建时间排序，后续可改为按播放量/收藏量
        List<Playlist> hotPlaylists = this.list(new LambdaQueryWrapper<Playlist>()
                .eq(Playlist::getStatus, 1)
                .orderByDesc(Playlist::getCreateTime)
                .last("LIMIT " + limit));
        
        // 存入缓存，过期时间 30 分钟
        stringRedisTemplate.opsForValue().set(cacheKey, cn.hutool.json.JSONUtil.toJsonStr(hotPlaylists), 30, TimeUnit.MINUTES);
        return Result.success(hotPlaylists);
    }

    @Override
    public Result getNewPlaylists(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        
        // 查询最新歌单：状态正常、按创建时间倒序
        List<Playlist> newPlaylists = this.list(new LambdaQueryWrapper<Playlist>()
                .eq(Playlist::getStatus, 1)
                .orderByDesc(Playlist::getCreateTime)
                .last("LIMIT " + limit));
        
        return Result.success(newPlaylists);
    }

    @Override
    public Result getRandomPlaylists(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        
        // 获取所有符合条件的歌单ID
        List<Long> allIds = this.listObjs(new LambdaQueryWrapper<Playlist>()
                .eq(Playlist::getStatus, 1)
                .select(Playlist::getId));
        
        if (allIds.isEmpty()) {
            return Result.success(new ArrayList<>());
        }
        
        // 随机选择
        Collections.shuffle(allIds);
        List<Long> randomIds = allIds.stream()
                .limit(limit)
                .toList();
        
        List<Playlist> randomPlaylists = this.listByIds(randomIds);
        return Result.success(randomPlaylists);
    }

    @Override
    public Result getPlaylistPage(Integer pageNum, Integer pageSize) {
        // 设置默认值
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        
        Page<Playlist> page = new Page<>(pageNum, pageSize);
        // 使用连表查询，获取创建者用户名
        IPage<Playlist> resultPage = playlistMapper.selectPlaylistWithUserName(page, 1);
        
        return Result.success(resultPage);
    }

    private void deleteUploadedFiles(Playlist playlist) {
        if (playlist.getCover() != null && !playlist.getCover().isEmpty()) {
            deleteUploadedFile(playlist.getCover());
        }
    }

    private void deleteUploadedFile(String fileUrl) {
        try {
            minioUtils.deleteFile(fileUrl);
        } catch (Exception ignored) {
        }
    }
}
