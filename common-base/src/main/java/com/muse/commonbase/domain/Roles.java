package com.muse.commonbase.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Roles {
    @TableId("roleid")
    private Integer roleId;
    @TableField("name")
    private String name;
}
