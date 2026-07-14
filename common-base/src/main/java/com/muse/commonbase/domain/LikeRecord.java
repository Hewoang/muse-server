package com.muse.commonbase.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 点赞实体类
 */
@Data
@TableName("like_record")
public class LikeRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField(value = "userid")
    private Long userId;

    /**
     * 点赞目标类型：0-歌曲，1-歌单
     */
    @TableField(value = "`type`")
    private Integer type;

    /**
     * 点赞目标ID
     */
    @TableField(value = "targetid")
    private Long targetId;

    /**
     * 状态：1-有效点赞，0-取消点赞
     */
    @TableField(value = "`status`")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(value = "`create`", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
