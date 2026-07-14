package com.muse.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muse.commonbase.domain.LikeRecord;
import com.muse.musicserver.entity.Playlist;
import com.muse.musicserver.vo.SongVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface LikeRecordMapper extends BaseMapper<LikeRecord> {

    /**
     * 获取用户点赞的歌曲列表（包含歌曲详细信息）
     */
    IPage<SongVO> getUserLikedSongs(Page<SongVO> page, @Param("userId") Long userId, @Param("type") Integer type);

    /**
     * 获取用户点赞的歌单列表（包含歌单详细信息）
     */
    IPage<Playlist> getUserLikedPlaylists(Page<Playlist> page, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM like_record WHERE targetid = #{targetId} AND type = #{type} AND status = 1")
    Long selectLikeCount(@Param("targetId") Long targetId, @Param("type") Integer type);
}
