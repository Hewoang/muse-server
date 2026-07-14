package com.muse.commonbase.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Builder;
import lombok.Data;


import java.time.LocalDateTime;

@Data
@Builder
@TableName("user")
public class User {
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(value = "userid", type = IdType.ASSIGN_ID)
    private Long userId;
    @TableField("username")
    private String username;
    @TableField("password")
    private String password;
    @TableField("`e-mail`")
    private String email;
    @TableField("monicker")
    private String monicker;
    @TableField("avatar")
    private String avatar;
    @TableField(value = "`create`", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "`update`", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableField("status")
    private Integer status;
}
