package com.muse.musicserver.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * 歌曲视图对象（包含关联的歌手、专辑、曲风信息）
 */
@Data
public class SongVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 歌曲ID
     */
    private Long id;

    /**
     * 歌曲名称
     */
    private String name;

    /**
     * 专辑名称
     */
    private String album;

    /**
     * 歌词
     */
    private String lyrics;

    /**
     * 歌曲时长
     */
    private String duration;

    /**
     * 封面URL
     */
    private String cover;

    /**
     * 歌曲URL
     */
    private String audio;

    /**
     * 发行时间
     */
    private LocalDate releaseTime;

    /**
     * 歌手名字（多个歌手用、分隔）
     */
    private String artist;

    /**
     * 曲风名字（多个曲风用、分隔）
     */
    private String genre;

    /**
     * 当前用户是否已点赞
     */
    private Integer isLiked;
}
