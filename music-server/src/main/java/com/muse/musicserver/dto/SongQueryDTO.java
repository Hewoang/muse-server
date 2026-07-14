package com.muse.musicserver.dto;

import lombok.Data;

/**
 * 歌曲查询DTO
 */
@Data
public class SongQueryDTO {
    
    /**
     * 页码，默认第1页
     */
    private Integer pageNum = 1;
    
    /**
     * 每页大小，默认10条
     */
    private Integer pageSize = 10;
    
    /**
     * 歌曲名称（模糊查询）
     */
    private String songName;
    
    /**
     * 歌手名称（模糊查询）
     */
    private String artist;
    
    /**
     * 专辑名称（模糊查询）
     */
    private String album;
    
    /**
     * 曲风
     */
    private String genre;
}
