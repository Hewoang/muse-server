package com.muse.musicserver.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.InnerField;
import org.springframework.data.elasticsearch.annotations.MultiField;

import java.io.Serializable;

/**
 * 歌手实体类
 */
@Data
@TableName("artist")
@Document(indexName = "singer")
public class Singer implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Id
    private Long id;

    /**
     * 歌手姓名
     */
    @MultiField(
        mainField = @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart"),
        otherFields = {
            @InnerField(suffix = "keyword", type = FieldType.Keyword)
        }
    )
    private String name;

    /**
     * 性别：0-女，1-男，2-组合
     */
    @Field(type = FieldType.Integer)
    private Integer gender;

    /**
     * 头像
     */
    @Field(type = FieldType.Keyword)
    private String avatar;

    /**
     * 生日
     */
    @Field(type = FieldType.Keyword)
    private String birth;

    /**
     * 国家
     */
    @Field(type = FieldType.Keyword)
    private String country;

    /**
     * 介绍
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String introduction;

    /**
     * 歌曲数量（ES搜索用）
     */
    @TableField(exist = false)
    @Field(type = FieldType.Integer)
    private Integer songCount;

    /**
     * 粉丝数（ES搜索用）
     */
    @TableField(exist = false)
    @Field(type = FieldType.Integer)
    private Integer fanCount;

    /**
     * ES高亮后的歌手名
     */
    @TableField(exist = false)
    @Field(type = FieldType.Text, index = false)
    private String highlightedName;
}
