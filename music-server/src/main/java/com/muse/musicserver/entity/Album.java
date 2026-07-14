package com.muse.musicserver.entity;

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
 * 专辑实体类
 */
@Data
@TableName("albums")
@Document(indexName = "album")
public class Album implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 专辑ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Id
    private Long id;

    /**
     * 标题
     */
    @MultiField(
        mainField = @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart"),
        otherFields = {
            @InnerField(suffix = "keyword", type = FieldType.Keyword)
        }
    )
    private String title;

    /**
     * 封面URL
     */
    @Field(type = FieldType.Keyword)
    private String cover;

    /**
     * 描述
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String description;

    /**
     * 歌手名称（ES搜索用）
     */
    @TableField(exist = false)
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String artist;

    /**
     * 歌曲数量（ES搜索用）
     */
    @TableField(exist = false)
    @Field(type = FieldType.Integer)
    private Integer songCount;

    /**
     * 发行时间（ES搜索用）
     */
    @Field(type = FieldType.Date)
    @TableField(exist = false)
    private LocalDate releaseTime;

    /**
     * 点赞数（ES搜索用）
     */
    @TableField(exist = false)
    @Field(type = FieldType.Integer)
    private Integer likeCount;

    /**
     * ES高亮后的专辑名
     */
    @TableField(exist = false)
    @Field(type = FieldType.Text, index = false)
    private String highlightedTitle;
}
