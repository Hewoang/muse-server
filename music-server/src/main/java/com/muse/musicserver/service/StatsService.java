package com.muse.musicserver.service;

import com.muse.musicserver.dto.*;

import java.util.List;

public interface StatsService {
    StatsOverview getOverview();
    List<TopSongItem> getTopSongs(int limit);
    List<GenreDistributionItem> getGenreDistribution();
    List<TopSingerItem> getTopSingers(int limit);
}
