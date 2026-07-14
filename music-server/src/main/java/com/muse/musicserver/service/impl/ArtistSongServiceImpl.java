package com.muse.musicserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.muse.commonbase.result.Result;
import com.muse.musicserver.entity.ArtistSong;
import com.muse.musicserver.mapper.ArtistSongMapper;
import com.muse.musicserver.service.ArtistSongService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArtistSongServiceImpl implements ArtistSongService {

    @Resource
    private ArtistSongMapper artistSongMapper;

    @Override
    public Result addArtistSong(Long artistId, Long songId) {
        // 检查是否已存在关联
        ArtistSong existing = artistSongMapper.selectOne(
                new LambdaQueryWrapper<ArtistSong>()
                        .eq(ArtistSong::getArtistId, artistId)
                        .eq(ArtistSong::getSongId, songId)
        );
        if (existing != null) {
            return Result.error("该歌手和歌曲已经关联");
        }

        ArtistSong artistSong = new ArtistSong();
        artistSong.setArtistId(artistId);
        artistSong.setSongId(songId);

        if (artistSongMapper.insert(artistSong) <= 0) {
            return Result.error("歌手歌曲关联失败");
        }
        return Result.success("歌手歌曲关联成功");
    }

    @Override
    public Result deleteArtistSong(Long artistId, Long songId) {
        if (artistSongMapper.delete(
                new LambdaQueryWrapper<ArtistSong>()
                        .eq(ArtistSong::getArtistId, artistId)
                        .eq(ArtistSong::getSongId, songId)
        ) <= 0) {
            return Result.error("歌手歌曲关联删除失败");
        }
        return Result.success("歌手歌曲关联删除成功");
    }

    @Override
    public Result getArtistsBySongId(Long songId) {
        List<ArtistSong> list = artistSongMapper.selectList(
                new LambdaQueryWrapper<ArtistSong>().eq(ArtistSong::getSongId, songId)
        );
        return Result.success(list);
    }

    @Override
    public Result getSongsByArtistId(Long artistId) {
        List<ArtistSong> list = artistSongMapper.selectList(
                new LambdaQueryWrapper<ArtistSong>().eq(ArtistSong::getArtistId, artistId)
        );
        return Result.success(list);
    }
}
