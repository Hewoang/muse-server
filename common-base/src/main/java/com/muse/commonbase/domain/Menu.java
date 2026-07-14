package com.muse.commonbase.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Menu {
    @TableId("menuid")
    private Integer menuId;
    @TableField("parentid")
    private Integer parentId;
    @TableField("name")
    private String name;
    @TableField("path")
    private String path;
    @TableField("perms")
    private String perms;
    @TableField("icon")
    private String icon;
    @TableField("type")
    private Integer type;

    @TableField(exist = false)
    private String roleids;

    @TableField(exist = false)
    private String roles;

    @TableField(exist = false)
    private List<Menu> children;
}
