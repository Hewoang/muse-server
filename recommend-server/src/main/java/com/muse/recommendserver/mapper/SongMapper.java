package com.muse.recommendserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.muse.commonbase.domain.Song;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SongMapper extends BaseMapper<Song> {

    List<Long> selectTopSongsByIds(@Param("list") List<Long> songIds,@Param("limit") Integer limit);
}
