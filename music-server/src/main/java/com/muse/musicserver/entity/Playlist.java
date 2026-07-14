package com.muse.musicserver.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.InnerField;
import org.springframework.data.elasticsearch.annotations.MultiField;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 歌单实体类
 */
@Data
@TableName("playlist")
@Document(indexName = "playlist")
public class Playlist implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 歌单ID
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Id
    private Long id;

    /**
     * 歌单标题
     */
    @MultiField(
        mainField = @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart"),
        otherFields = {
            @InnerField(suffix = "keyword", type = FieldType.Keyword)
        }
    )
    @TableField("title")
    private String title;

    /**
     * 歌单封面
     */
    @Field(type = FieldType.Keyword)
    @TableField("cover")
    private String cover;

    /**
     * 歌单描述
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    @TableField("description")
    private String description;

    /**
     * 创建者用户ID
     */
    @Field(type = FieldType.Long)
    @JsonSerialize(using = ToStringSerializer.class)
    @TableField("userid")
    private Long userId;

    /**
     * 创建者用户名（ES搜索用）
     */
    @TableField(exist = false)
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String userName;

    /**
     * 状态
     */
    @Field(type = FieldType.Integer)
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @Transient
    @TableField(value = "`create`", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Transient
    @TableField(value = "`update`", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 歌曲数量（ES搜索用）
     */
    @TableField(exist = false)
    @Field(type = FieldType.Integer)
    private Integer songCount;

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
     * ES高亮后的歌单名
     */
    @TableField(exist = false)
    @Field(type = FieldType.Text, index = false)
    private String highlightedTitle;

    /**
     * 当前用户是否已点赞（非数据库字段）
     */
    @TableField(exist = false)
    private Integer isLiked;
}
