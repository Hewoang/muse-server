package com.muse.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muse.musicserver.entity.Playlist;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 歌单 Mapper 接口
 */
@Mapper
public interface PlaylistMapper extends BaseMapper<Playlist> {

    @Select("SELECT COUNT(*) FROM playlist_song WHERE playlistid = #{playlistId}")
    Integer selectSongCountByPlaylistId(@Param("playlistId") Long playlistId);

    /**
     * 分页查询歌单列表（包含创建者用户名）
     */
    IPage<Playlist> selectPlaylistWithUserName(Page<Playlist> page, @Param("status") Integer status);
}
