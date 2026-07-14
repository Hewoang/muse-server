package com.muse.musicserver.mapper;

import com.muse.musicserver.dto.GenreDistributionItem;
import com.muse.musicserver.dto.TopSingerItem;
import com.muse.musicserver.dto.TopSongItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StatsMapper {

    @Select("SELECT s.id AS songId, s.`name` AS songName, COUNT(lr.id) AS likeCount " +
            "FROM song s " +
            "JOIN like_record lr ON lr.targetid = s.id AND lr.type = 0 AND lr.status = 1 " +
            "GROUP BY s.id, s.`name` " +
            "ORDER BY likeCount DESC " +
            "LIMIT #{limit}")
    List<TopSongItem> selectTopSongs(@Param("limit") int limit);

    @Select("SELECT g.id AS genreId, g.`name` AS genreName, COUNT(sg.songId) AS songCount " +
            "FROM genres g " +
            "LEFT JOIN song_genre sg ON g.id = sg.genreid " +
            "GROUP BY g.id, g.`name` " +
            "ORDER BY songCount DESC")
    List<GenreDistributionItem> selectGenreDistribution();

    @Select("SELECT a.id AS singerId, a.`name` AS singerName, COUNT(asg.songid) AS songCount " +
            "FROM artist a " +
            "JOIN artist_song asg ON a.id = asg.artistid " +
            "GROUP BY a.id, a.`name` " +
            "ORDER BY songCount DESC " +
            "LIMIT #{limit}")
    List<TopSingerItem> selectTopSingers(@Param("limit") int limit);
}
