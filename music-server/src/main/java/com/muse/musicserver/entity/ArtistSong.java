package com.muse.musicserver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * 歌手歌曲关联实体类
 */
@Data
@TableName("artist_song")
public class ArtistSong implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 歌手ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableField("artistid")
    private Long artistId;

    /**
     * 歌曲ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableField("songid")
    private Long songId;
}