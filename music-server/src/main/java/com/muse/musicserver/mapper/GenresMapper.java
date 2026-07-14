package com.muse.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.muse.musicserver.entity.Genres;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GenresMapper extends BaseMapper<Genres> {
}
