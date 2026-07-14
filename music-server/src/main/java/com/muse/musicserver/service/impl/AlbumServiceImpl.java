package com.muse.musicserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muse.commonbase.result.Result;
import com.muse.commoncore.utils.MinioUtils;
import com.muse.musicserver.entity.Album;
import com.muse.musicserver.mapper.AlbumMapper;
import com.muse.musicserver.service.AlbumService;
import com.muse.musicserver.service.SearchService;
import com.muse.musicserver.vo.AlbumVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class AlbumServiceImpl implements AlbumService {

    @Resource
    private AlbumMapper albumMapper;

    @Resource
    private SearchService searchService;

    @Resource
    private MinioUtils minioUtils;

    @Override
    public Result addAlbum(Album album) {
        if (albumMapper.insert(album) <= 0) {
            return Result.error("专辑添加失败");
        }
        searchService.syncAlbumToES(album.getId());
        return Result.success("专辑添加成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteAlbum(Long albumId) {
        Album album = albumMapper.selectById(albumId);
        if (album == null) {
            return Result.error("专辑不存在");
        }

        if (album.getCover() != null && !album.getCover().isEmpty()) {
            try {
                minioUtils.deleteFile(album.getCover());
                log.info("专辑封面已删除: {}", album.getCover());
            } catch (Exception e) {
                log.error("专辑封面删除失败: {}, 路径: {}", e.getMessage(), album.getCover());
            }
        }

        if (albumMapper.deleteById(albumId) <= 0) {
            return Result.error("专辑删除失败");
        }
        searchService.deleteAlbumFromES(albumId);
        return Result.success("专辑删除成功");
    }

    @Override
    public Result updateAlbum(Album album) {
        if (albumMapper.updateById(album) <= 0) {
            return Result.error("专辑更新失败");
        }
        searchService.syncAlbumToES(album.getId());
        return Result.success("专辑更新成功");
    }

    @Override
    public Result getAlbumById(Long albumId) {
        Album album = albumMapper.selectById(albumId);
        if (album == null) {
            return Result.error("专辑不存在");
        }
        return Result.success(album);
    }

    @Override
    public Result getAlbumPage(Integer pageNum, Integer pageSize, String albumName) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        Page<AlbumVO> page = new Page<>(pageNum, pageSize);
        IPage<AlbumVO> albumPage = albumMapper.selectPageAndCount(page, albumName);
        return Result.success(albumPage);
    }

    @Override
    public Result getAlbumPage(Integer pageNum, Integer pageSize) {
        return getAlbumPage(pageNum, pageSize, null);
    }

    @Override
    public Result getAllAlbum() {
        return Result.success(albumMapper.selectList(null));
    }

    @Override
    public Result getRandomAlbums(Integer limit) {
        // 设置默认值为10
        if (limit == null || limit < 1) {
            limit = 10;
        }
        // 限制最大数量，防止查询过多数据
        if (limit > 100) {
            limit = 100;
        }
        
        List<AlbumVO> albums = albumMapper.selectRandomAlbums(limit);
        return Result.success(albums);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result batchDeleteAlbums(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的专辑");
        }
        for (Long id : ids) {
            Result result = deleteAlbum(id);
            if (result.getCode() != 0 && result.getCode() != 200) {
                throw new RuntimeException("专辑 " + id + " 删除失败");
            }
        }
        return Result.success("成功删除" + ids.size() + "个专辑");
    }

    @Override
    public Result getAlbumDetailById(Long albumId) {
        if (albumId == null) {
            return Result.error("专辑ID不能为空");
        }
        
        AlbumVO albumVO = albumMapper.selectAlbumById(albumId);
        if (albumVO == null) {
            return Result.error("专辑不存在");
        }
        
        return Result.success(albumVO);
    }

    @Override
    public Result getAlbumsBySingerId(Long singerId) {
        if (singerId == null) {
            return Result.error("歌手ID不能为空");
        }

        List<AlbumVO> albums = albumMapper.selectBySingerId(singerId);
        return Result.success(albums);
    }
}
