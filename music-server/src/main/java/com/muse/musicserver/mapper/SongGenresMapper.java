package com.muse.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.muse.musicserver.entity.SongGenre;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SongGenresMapper extends BaseMapper<SongGenre> {

    @Select("SELECT g.name FROM genres g JOIN song_genre sg ON g.id = sg.genreid WHERE sg.songid = #{songId}")
    List<String> selectGenreNamesBySongId(@Param("songId") Long songId);
}
