package com.muse.commonbase.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("audit")
public class Audit {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    @TableField("userid")
    private Long userId;

    @TableField("reason")
    private String reason;

    @TableField("status")
    private Integer status;

    @TableField(value = "createtime", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "updatetime", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
