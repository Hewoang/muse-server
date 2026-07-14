package com.muse.musicserver.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;

/**
 * 专辑视图对象（包含歌手信息和首首歌封面）
 */
@Data
public class AlbumVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 专辑ID
     */
    private Long id;

    /**
     * 专辑名称
     */
    private String title;

    /**
     * 歌手名字（多个歌手用、分隔）
     */
    private String artist;

    /**
     * 专辑封面
     */
    private String cover;

    /**
     * 专辑描述
     */
    private String description;

    /**
     * 第一首歌的封面
     */
    private String songCover;

    /**
     * 歌曲数量
     */
    private Integer count;
}
