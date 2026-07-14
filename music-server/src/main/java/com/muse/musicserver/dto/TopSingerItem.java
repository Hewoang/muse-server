package com.muse.musicserver.dto;

import lombok.Data;

@Data
public class TopSingerItem {
    private Long singerId;
    private String singerName;
    private Integer songCount;
}
