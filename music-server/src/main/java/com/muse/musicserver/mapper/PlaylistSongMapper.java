package com.muse.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.muse.musicserver.entity.PlaylistSong;
import org.apache.ibatis.annotations.Mapper;

/**
 * 歌曲歌单关联 Mapper 接口
 */
@Mapper
public interface PlaylistSongMapper extends BaseMapper<PlaylistSong> {
}
