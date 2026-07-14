package com.muse.musicserver.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muse.commonbase.result.Result;
import com.muse.musicserver.entity.Genres;
import com.muse.musicserver.mapper.GenresMapper;
import com.muse.musicserver.service.GenresService;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class GenresServiceImpl implements GenresService {

    @Resource
    private GenresMapper genresMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    private static final String GENRES_CACHE_KEY = "GENRES:ALL";
    private static final long CACHE_EXPIRE_DAYS = 7;

    @Override
    public Result addGenres(Genres genres) {
        if (genresMapper.insert(genres) <= 0) {
            return Result.error("曲风添加失败");
        }
        
        // 清除缓存
        stringRedisTemplate.delete(GENRES_CACHE_KEY);
        
        return Result.success("曲风添加成功");
    }

    @Override
    public Result deleteGenres(Integer genresId) {
        if (genresMapper.deleteById(genresId) <= 0) {
            return Result.error("曲风删除失败");
        }
        
        // 清除缓存
        stringRedisTemplate.delete(GENRES_CACHE_KEY);
        
        return Result.success("曲风删除成功");
    }

    @Override
    public Result updateGenres(Genres genres) {
        if (genresMapper.updateById(genres) <= 0) {
            return Result.error("曲风更新失败");
        }
        
        // 清除缓存
        stringRedisTemplate.delete(GENRES_CACHE_KEY);
        
        return Result.success("曲风更新成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result batchDeleteGenres(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的曲风");
        }
        for (Integer id : ids) {
            Result result = deleteGenres(id);
            if (result.getCode() != 0 && result.getCode() != 200) {
                throw new RuntimeException("曲风 " + id + " 删除失败");
            }
        }
        return Result.success("成功删除" + ids.size() + "个曲风");
    }

    @Override
    public Result getGenresById(Integer genresId) {
        Genres genres = genresMapper.selectById(genresId);
        if (genres == null) {
            return Result.error("曲风不存在");
        }
        return Result.success(genres);
    }

    @Override
    public Result getGenresPage(Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        Page<Genres> page = new Page<>(pageNum, pageSize);
        IPage<Genres> genresPage = genresMapper.selectPage(page, new LambdaQueryWrapper<Genres>());
        return Result.success(genresPage);
    }

    @Override
    public Result getAllGenres() {
        // 1. 先查 Redis 缓存
        String cacheData = stringRedisTemplate.opsForValue().get(GENRES_CACHE_KEY);
        if (cacheData != null && !cacheData.isEmpty()) {
            List<Genres> genresList = JSONUtil.toList(cacheData, Genres.class);
            return Result.success(genresList);
        }

        // 2. 缓存未命中，查询数据库
        List<Genres> genresList = genresMapper.selectList(null);
        
        // 3. 存入 Redis，过期时间 7 天
        if (genresList != null && !genresList.isEmpty()) {
            String jsonData = JSONUtil.toJsonStr(genresList);
            stringRedisTemplate.opsForValue().set(GENRES_CACHE_KEY, jsonData, CACHE_EXPIRE_DAYS, TimeUnit.DAYS);
        }
        
        return Result.success(genresList);
    }
}
