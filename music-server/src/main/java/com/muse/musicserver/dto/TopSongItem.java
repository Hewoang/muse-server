package com.muse.musicserver.dto;

import lombok.Data;

@Data
public class TopSongItem {
    private Long songId;
    private String songName;
    private Integer likeCount;
}
