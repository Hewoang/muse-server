package com.muse.commonbase.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.InnerField;
import org.springframework.data.elasticsearch.annotations.MultiField;


import java.io.Serializable;
import java.time.LocalDate;

/**
 * 歌曲实体类
 */
@Data
@TableName("song")
@Document(indexName = "song")
public class Song implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 歌曲ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Id
    private Long id;

    /**
     * 歌曲名称
     */
    @MultiField(
        mainField = @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart"),
        otherFields = {
            @InnerField(suffix = "keyword", type = FieldType.Keyword)
        }
    )
    private String name;

    /**
     * 专辑ID
     */
    @Field(type = FieldType.Long)
    @TableField(value = "albumid")
    private Long albumId;

    /**
     * 专辑标题（ES搜索用）
     */
    @TableField(exist = false)
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String album;

    /**
     * 歌词
     */
    @Field(type = FieldType.Keyword, index = false)
    private String lyrics;

    /**
     * 歌曲时长
     */
    @Field(type = FieldType.Keyword)
    private String duration;

    /**
     * 封面URL
     */
    @Field(type = FieldType.Keyword)
    private String cover;

    /**
     * 歌曲URL
     */
    @Field(type = FieldType.Keyword)
    private String audio;

    /**
     * 发行时间
     */
    @Field(type = FieldType.Date)
    @TableField(value = "releasetime")
    private LocalDate releaseTime;

    /**
     * 歌手名称（ES搜索用）
     */
    @TableField(exist = false)
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String artist;

    /**
     * 流派名称（ES搜索用）
     */
    @TableField(exist = false)
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String genre;

    /**
     * 点赞数（ES搜索用）
     */
    @TableField(exist = false)
    @Field(type = FieldType.Integer)
    private Integer likeCount;

    /**
     * 播放次数（ES搜索用）
     */
    @TableField(exist = false)
    @Field(type = FieldType.Long)
    private Long playCount;

    /**
     * ES高亮后的歌曲名
     */
    @TableField(exist = false)
    @Field(type = FieldType.Text, index = false)
    private String highlightedName;
}
