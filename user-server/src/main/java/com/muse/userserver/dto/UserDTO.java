package com.muse.userserver.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息 DTO（不包含敏感字段 password）
 */
@Data
@Builder
public class UserDTO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    private String username;
    private String email;
    private String monicker;
    private String avatar;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer status;
    private String role;  // 角色名称
}
