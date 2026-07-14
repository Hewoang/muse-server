package com.muse.musicserver.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * 点赞请求DTO
 */
@Data
public class LikeRequest {

    /**
     * 点赞目标类型：0-歌曲，1-歌单
     */
    private Integer type;

    /**
     * 点赞目标ID
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long targetId;
}
