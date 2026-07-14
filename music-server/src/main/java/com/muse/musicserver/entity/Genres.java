package com.muse.musicserver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 曲风实体类
 */
@Data
@TableName("genres")
public class Genres implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 曲风ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 名称
     */
    private String name;
}
