package com.muse.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muse.musicserver.entity.Album;
import com.muse.musicserver.vo.AlbumVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AlbumMapper extends BaseMapper<Album> {
    
    /**
     * 随机查询指定数量的专辑（包含歌手信息和首首歌封面）
     */
    List<AlbumVO> selectRandomAlbums(int limit);

    /**
     * 根据id查询专辑（包含歌手信息）
     */
    AlbumVO selectAlbumById(Long id);

    /**
     * 分页查询专辑（包含歌曲数量）
     */
    IPage<AlbumVO> selectPageAndCount(Page<AlbumVO> page, @Param("albumName") String albumName);

    @Select("SELECT GROUP_CONCAT(DISTINCT ar.name SEPARATOR '、') FROM song s JOIN artist_song asg ON s.id = asg.songid JOIN artist ar ON asg.artistid = ar.id WHERE s.albumid = #{albumId}")
    String selectSingerNamesByAlbumId(@Param("albumId") Long albumId);

    @Select("SELECT COUNT(*) FROM song WHERE albumid = #{albumId}")
    Integer selectSongCountByAlbumId(@Param("albumId") Long albumId);

    @Select("SELECT s.cover FROM song s WHERE s.albumid = #{albumId} ORDER BY s.id LIMIT 1")
    String selectFirstSongCoverByAlbumId(@Param("albumId") Long albumId);

    /**
     * 根据歌手ID查询专辑列表
     */
    List<AlbumVO> selectBySingerId(@Param("singerId") Long singerId);
}
