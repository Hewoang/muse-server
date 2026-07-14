package com.muse.musicserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.muse.commonbase.result.Result;
import com.muse.musicserver.entity.SongGenre;
import com.muse.musicserver.mapper.SongGenresMapper;
import com.muse.musicserver.service.SongGenresService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SongGenresServiceImpl implements SongGenresService {

    @Resource
    private SongGenresMapper songGenresMapper;

    @Override
    public Result addSongGenres(Long songId, Long genreId) {
        // 检查是否已存在关联
        SongGenre existing = songGenresMapper.selectOne(
                new LambdaQueryWrapper<SongGenre>()
                        .eq(SongGenre::getSongId, songId)
                        .eq(SongGenre::getGenreId, genreId)
        );
        if (existing != null) {
            return Result.error("该歌曲和曲风已经关联");
        }

        SongGenre songGenre = new SongGenre();
        songGenre.setSongId(songId);
        songGenre.setGenreId(genreId);

        if (songGenresMapper.insert(songGenre) <= 0) {
            return Result.error("歌曲曲风关联失败");
        }
        return Result.success("歌曲曲风关联成功");
    }

    @Override
    public Result deleteSongGenres(Long songId, Long genreId) {
        if (songGenresMapper.delete(
                new LambdaQueryWrapper<SongGenre>()
                        .eq(SongGenre::getSongId, songId)
                        .eq(SongGenre::getGenreId, genreId)
        ) <= 0) {
            return Result.error("歌曲曲风关联删除失败");
        }
        return Result.success("歌曲曲风关联删除成功");
    }

    @Override
    public Result getGenresBySongId(Long songId) {
        List<SongGenre> list = songGenresMapper.selectList(
                new LambdaQueryWrapper<SongGenre>().eq(SongGenre::getSongId, songId)
        );
        return Result.success(list);
    }

    @Override
    public Result getSongsByGenreId(Long genreId) {
        List<SongGenre> list = songGenresMapper.selectList(
                new LambdaQueryWrapper<SongGenre>().eq(SongGenre::getGenreId, genreId)
        );
        return Result.success(list);
    }
}
