package com.muse.musicserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muse.commonbase.result.Result;
import com.muse.commoncore.utils.MinioUtils;
import com.muse.musicserver.entity.Singer;
import com.muse.musicserver.mapper.SingerMapper;
import com.muse.musicserver.service.SearchService;
import com.muse.musicserver.service.SingerService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class SingerServiceImpl implements SingerService {

    @Resource
    private SingerMapper singerMapper;

    @Resource
    private SearchService searchService;

    @Resource
    private MinioUtils minioUtils;

    @Override
    public Result addSinger(Singer singer) {
        if (singerMapper.insert(singer) <= 0) {
            return Result.error("歌手添加失败");
        }
        searchService.syncSingerToES(singer.getId());
        return Result.success("歌手添加成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteSinger(Long singerId) {
        Singer singer = singerMapper.selectById(singerId);
        if (singer == null) {
            return Result.error("歌手不存在");
        }

        if (singer.getAvatar() != null && !singer.getAvatar().isEmpty()) {
            try {
                minioUtils.deleteFile(singer.getAvatar());
                log.info("歌手头像已删除: {}", singer.getAvatar());
            } catch (Exception e) {
                log.error("歌手头像删除失败: {}, 路径: {}", e.getMessage(), singer.getAvatar());
            }
        }

        if (singerMapper.deleteById(singerId) <= 0) {
            return Result.error("歌手删除失败");
        }
        searchService.deleteSingerFromES(singerId);
        return Result.success("歌手删除成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result batchDeleteSingers(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的歌手");
        }

        try {
            for (Long id : ids) {
                Singer singer = singerMapper.selectById(id);
                if (singer != null && singer.getAvatar() != null && !singer.getAvatar().isEmpty()) {
                    try {
                        minioUtils.deleteFile(singer.getAvatar());
                        log.info("歌手头像已删除: {}", singer.getAvatar());
                    } catch (Exception e) {
                        log.error("歌手头像删除失败: {}, 路径: {}", e.getMessage(), singer.getAvatar());
                    }
                }
            }

            int deletedCount = singerMapper.deleteBatchIds(ids);
            if (deletedCount <= 0) {
                return Result.error("歌手批量删除失败");
            }
            for (Long id : ids) {
                searchService.deleteSingerFromES(id);
            }
            return Result.success("成功删除" + deletedCount + "个歌手");
        } catch (Exception e) {
            throw new RuntimeException("歌手批量删除异常: " + e.getMessage(), e);
        }
    }

    @Override
    public Result updateSinger(Singer singer) {
        if (singerMapper.updateById(singer) <= 0) {
            return Result.error("歌手更新失败");
        }
        searchService.syncSingerToES(singer.getId());
        return Result.success("歌手更新成功");
    }

    @Override
    public Result getSingerById(Long singerId) {
        Singer singer = singerMapper.selectById(singerId);
        if (singer == null) {
            return Result.error("歌手不存在");
        }
        return Result.success(singer);
    }

    @Override
    public Result getSingerPage(Integer pageNum, Integer pageSize, String name) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        Page<Singer> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Singer> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like(Singer::getName, name);
        }
        IPage<Singer> singerPage = singerMapper.selectPage(page, wrapper);

        return Result.success(singerPage);
    }

    @Override
    public Result getAllSinger() {
        return Result.success(singerMapper.selectList(null));
    }
}
