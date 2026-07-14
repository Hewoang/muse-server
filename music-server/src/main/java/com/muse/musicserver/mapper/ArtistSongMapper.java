package com.muse.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.muse.musicserver.entity.ArtistSong;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ArtistSongMapper extends BaseMapper<ArtistSong> {

    @Select("SELECT a.name FROM artist a JOIN artist_song asg ON a.id = asg.artistid WHERE asg.songid = #{songId}")
    List<String> selectArtistNamesBySongId(@Param("songId") Long songId);

    @Select("SELECT COUNT(*) FROM artist_song WHERE artistid = #{artistId}")
    Integer countByArtistId(@Param("artistId") Long artistId);
}
