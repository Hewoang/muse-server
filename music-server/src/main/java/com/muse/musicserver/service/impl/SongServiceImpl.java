package com.muse.musicserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muse.commonbase.domain.LikeRecord;
import com.muse.commonbase.domain.Song;
import com.muse.commonbase.result.Result;
import com.muse.commoncore.utils.AuthUtils;
import com.muse.commoncore.utils.MinioUtils;
import com.muse.musicserver.dto.AddSongRequest;
import lombok.extern.slf4j.Slf4j;
import com.muse.musicserver.dto.SongQueryDTO;
import com.muse.musicserver.entity.*;
import com.muse.musicserver.mapper.*;
import com.muse.musicserver.service.SearchService;
import com.muse.musicserver.service.SongService;
import com.muse.musicserver.vo.SongVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class SongServiceImpl implements SongService {

    @Resource
    private SongMapper songMapper;

    @Resource
    private SearchService searchService;

    @Resource
    private ArtistSongMapper artistSongMapper;

    @Resource
    private SongGenresMapper songGenresMapper;

    @Resource
    private PlaylistSongMapper playlistSongMapper;

    @Resource
    private LikeRecordMapper likeRecordMapper;

    @Resource
    private MinioUtils minioUtils;

    @Resource
    private AlbumMapper albumMapper;

    @Resource
    private SingerMapper singerMapper;

    @Resource
    private GenresMapper genresMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result addSong(AddSongRequest req) {
        if (req.getName() == null || req.getName().trim().isEmpty()) {
            return Result.error("歌曲名称不能为空");
        }
        if (req.getAudio() == null || req.getAudio().trim().isEmpty()) {
            return Result.error("音频文件不能为空");
        }

        try {
            Long albumId = null;
            if (req.getAlbum() != null && !req.getAlbum().trim().isEmpty()) {
                Album existing = albumMapper.selectOne(
                        new LambdaQueryWrapper<Album>().eq(Album::getTitle, req.getAlbum().trim()));
                if (existing != null) {
                    albumId = existing.getId();
                } else {
                    Album newAlbum = new Album();
                    newAlbum.setTitle(req.getAlbum().trim());
                    newAlbum.setCover(req.getAlbumCover());
                    newAlbum.setDescription(req.getAlbumDescription());
                    albumMapper.insert(newAlbum);
                    searchService.syncAlbumToES(newAlbum.getId());
                    albumId = newAlbum.getId();
                }
            }

            Song song = new Song();
            song.setName(req.getName());
            song.setAlbumId(albumId);
            song.setDuration(req.getDuration());
            song.setCover(req.getCover());
            song.setAudio(req.getAudio());
            song.setLyrics(req.getLyrics());
            song.setReleaseTime(req.getReleaseTime());

            if (songMapper.insert(song) <= 0) {
                return Result.error("歌曲添加失败");
            }

            if (req.getArtist() != null && !req.getArtist().trim().isEmpty()) {
                String[] artistNames = req.getArtist().split(",");
                for (String name : artistNames) {
                    name = name.trim();
                    if (name.isEmpty()) continue;
                    Singer singer = singerMapper.selectOne(
                            new LambdaQueryWrapper<Singer>().eq(Singer::getName, name));
                    if (singer == null) {
                        singer = new Singer();
                        singer.setName(name);
                        singerMapper.insert(singer);
                    }
                    ArtistSong as = new ArtistSong();
                    as.setArtistId(singer.getId());
                    as.setSongId(song.getId());
                    artistSongMapper.insert(as);
                }
            }

            if (req.getGenre() != null && !req.getGenre().trim().isEmpty()) {
                String[] genreNames = req.getGenre().split(",");
                for (String name : genreNames) {
                    name = name.trim();
                    if (name.isEmpty()) continue;
                    Genres genre = genresMapper.selectOne(
                            new LambdaQueryWrapper<Genres>().eq(Genres::getName, name));
                    if (genre != null) {
                        SongGenre sg = new SongGenre();
                        sg.setSongId(song.getId());
                        sg.setGenreId(genre.getId().longValue());
                        songGenresMapper.insert(sg);
                    }
                }
            }

            searchService.syncSongToES(song.getId());
            return Result.success("歌曲添加成功");
        } catch (Exception e) {
            deleteUploadedFiles(req);
            throw e;
        }
    }

    private void deleteUploadedFiles(AddSongRequest req) {
        if (req.getCover() != null && !req.getCover().isEmpty()) {
            try { minioUtils.deleteFile(req.getCover()); } catch (Exception ignored) {}
        }
        if (req.getAudio() != null && !req.getAudio().isEmpty()) {
            try { minioUtils.deleteFile(req.getAudio()); } catch (Exception ignored) {}
        }
        if (req.getAlbumCover() != null && !req.getAlbumCover().isEmpty()) {
            try { minioUtils.deleteFile(req.getAlbumCover()); } catch (Exception ignored) {}
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteSong(Long songId) {
        Song song = songMapper.selectById(songId);
        if (song == null) {
            return Result.error("歌曲不存在");
        }

        if (song.getCover() != null && !song.getCover().isEmpty()) {
            try {
                minioUtils.deleteFile(song.getCover());
                log.info("封面文件已删除: {}", song.getCover());
            } catch (Exception e) {
                log.error("封面文件删除失败: {}, 路径: {}", e.getMessage(), song.getCover());
            }
        }
        if (song.getAudio() != null && !song.getAudio().isEmpty()) {
            try {
                minioUtils.deleteFile(song.getAudio());
                log.info("音频文件已删除: {}", song.getAudio());
            } catch (Exception e) {
                log.error("音频文件删除失败: {}, 路径: {}", e.getMessage(), song.getAudio());
            }
        }

        artistSongMapper.delete(new LambdaQueryWrapper<ArtistSong>().eq(ArtistSong::getSongId, songId));
        songGenresMapper.delete(new LambdaQueryWrapper<SongGenre>().eq(SongGenre::getSongId, songId));
        playlistSongMapper.delete(new LambdaQueryWrapper<PlaylistSong>().eq(PlaylistSong::getSongId, songId));
        likeRecordMapper.delete(new LambdaQueryWrapper<LikeRecord>().eq(LikeRecord::getTargetId, songId));

        if (songMapper.deleteById(songId) <= 0) {
            return Result.error("歌曲删除失败");
        }

        searchService.deleteSongFromES(songId);

        return Result.success("歌曲删除成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateSong(Song song) {
        if (song.getAlbum() != null && !song.getAlbum().trim().isEmpty()) {
            Album existing = albumMapper.selectOne(
                    new LambdaQueryWrapper<Album>().eq(Album::getTitle, song.getAlbum().trim()));
            if (existing == null) {
                return Result.error("专辑不存在: " + song.getAlbum().trim());
            }
            song.setAlbumId(existing.getId());
        }

        artistSongMapper.delete(new LambdaQueryWrapper<ArtistSong>().eq(ArtistSong::getSongId, song.getId()));
        if (song.getArtist() != null && !song.getArtist().trim().isEmpty()) {
            String[] artistNames = song.getArtist().split(",");
            for (String name : artistNames) {
                name = name.trim();
                if (name.isEmpty()) continue;
                Singer singer = singerMapper.selectOne(
                        new LambdaQueryWrapper<Singer>().eq(Singer::getName, name));
                if (singer == null) {
                    singer = new Singer();
                    singer.setName(name);
                    singerMapper.insert(singer);
                }
                ArtistSong as = new ArtistSong();
                as.setArtistId(singer.getId());
                as.setSongId(song.getId());
                artistSongMapper.insert(as);
            }
        }

        songGenresMapper.delete(new LambdaQueryWrapper<SongGenre>().eq(SongGenre::getSongId, song.getId()));
        if (song.getGenre() != null && !song.getGenre().trim().isEmpty()) {
            String[] genreNames = song.getGenre().split(",");
            for (String name : genreNames) {
                name = name.trim();
                if (name.isEmpty()) continue;
                Genres genre = genresMapper.selectOne(
                        new LambdaQueryWrapper<Genres>().eq(Genres::getName, name));
                if (genre != null) {
                    SongGenre sg = new SongGenre();
                    sg.setSongId(song.getId());
                    sg.setGenreId(genre.getId().longValue());
                    songGenresMapper.insert(sg);
                }
            }
        }

        if (songMapper.updateById(song) <= 0) {
            return Result.error("歌曲更新失败");
        }
        searchService.syncSongToES(song.getId());
        return Result.success("歌曲更新成功");
    }

    @Override
    public Result getSongById(Long songId) {
        Song song = songMapper.selectById(songId);
        if (song == null) {
            return Result.error("歌曲不存在");
        }
        return Result.success(song);
    }

    @Override
    public Result getSongPage(SongQueryDTO queryDTO) {

        Integer pageNum = queryDTO.getPageNum();
        Integer pageSize = queryDTO.getPageSize();

        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        Page<SongVO> page = new Page<>(pageNum, pageSize);
        IPage<SongVO> songVOPage = songMapper.selectSongVOPage(page, queryDTO);

        return Result.success(songVOPage);
    }

    @Override
    public Result getAllSong() {
        return Result.success(songMapper.selectList(null));
    }

    @Override
    public Result getSongsByAlbumId(Long albumId) {
        if (albumId == null) {
            return Result.error("专辑ID不能为空");
        }
        Long userid = AuthUtils.getLoginUser().getUserid();
        
        List<SongVO> songs = songMapper.selectByAlbumId(albumId, userid);
        return Result.success(songs);
    }

    @Override
    public Result getSongsByPlaylistId(Long playlistId) {
        if (playlistId == null) {
            return Result.error("歌单ID不能为空");
        }
        Long userid = AuthUtils.getLoginUser().getUserid();

        List<SongVO> songs = songMapper.selectByPlaylistId(playlistId, userid);
        return Result.success(songs);
    }

    @Override
    public Result getSongsBySingerId(Long singerId) {
        if (singerId == null) {
            return Result.error("歌手ID不能为空");
        }
        Long userid = AuthUtils.getLoginUser().getUserid();

        List<SongVO> songs = songMapper.selectBySingerId(singerId, userid);
        return Result.success(songs);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result batchDeleteSongs(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的歌曲");
        }
        if (ids.size() > 10) {
            return Result.error("批量删除最多支持10首歌曲");
        }
        for (Long id : ids) {
            Result result = deleteSong(id);
            if (result.getCode() != 0 && result.getCode() != 200) {
                throw new RuntimeException("歌曲 " + id + " 删除失败: " + result.getMessage());
            }
        }
        return Result.success("成功删除" + ids.size() + "首歌曲");
    }

    @Override
    public Result getSongsByIds(List<Long> ids) {
        List<SongVO> songs = songMapper.selectSongVOBatchIds(ids);
        return Result.success(songs);
    }

    /**
     * 随机获取歌曲列表
     */
    @Override
    public Result getRandSongPage(Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        Long userid = AuthUtils.getLoginUser().getUserid();

        Page<SongVO> page = new Page<>(pageNum, pageSize);
        IPage<SongVO> songVOIPage = songMapper.selectRandSongPage(page, userid);
        return Result.success(songVOIPage);
    }
}
