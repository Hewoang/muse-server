package com.muse.musicserver.service.impl;

import com.muse.musicserver.dto.*;
import com.muse.musicserver.mapper.*;
import com.muse.musicserver.service.StatsService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatsServiceImpl implements StatsService {

    @Resource
    private SongMapper songMapper;

    @Resource
    private AlbumMapper albumMapper;

    @Resource
    private SingerMapper singerMapper;

    @Resource
    private PlaylistMapper playlistMapper;

    @Resource
    private ExternalUserMapper externalUserMapper;

    @Resource
    private StatsMapper statsMapper;

    @Override
    public StatsOverview getOverview() {
        StatsOverview overview = new StatsOverview();
        overview.setUserCount(externalUserMapper.countAllUsers());
        overview.setSongCount(songMapper.selectCount(null));
        overview.setAlbumCount(albumMapper.selectCount(null));
        overview.setSingerCount(singerMapper.selectCount(null));
        overview.setPlaylistCount(playlistMapper.selectCount(null));
        return overview;
    }

    @Override
    public List<TopSongItem> getTopSongs(int limit) {
        return statsMapper.selectTopSongs(limit);
    }

    @Override
    public List<GenreDistributionItem> getGenreDistribution() {
        return statsMapper.selectGenreDistribution();
    }

    @Override
    public List<TopSingerItem> getTopSingers(int limit) {
        return statsMapper.selectTopSingers(limit);
    }
}
