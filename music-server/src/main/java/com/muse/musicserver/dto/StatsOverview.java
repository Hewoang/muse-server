package com.muse.musicserver.dto;

import lombok.Data;

@Data
public class StatsOverview {
    private Long userCount;
    private Long songCount;
    private Long albumCount;
    private Long singerCount;
    private Long playlistCount;
}
