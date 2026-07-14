package com.muse.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muse.musicserver.dto.SongQueryDTO;
import com.muse.commonbase.domain.Song;
import com.muse.musicserver.vo.SongVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SongMapper extends BaseMapper<Song> {

    
    /**
     * 统计符合条件的歌曲数量
     */
    Long countSongs(@Param("query") SongQueryDTO queryDTO);
    
    /**
     * 分页查询歌曲VO（支持多条件筛选）- 返回完整SongVO对象（包含歌手、曲风列表）
     */
    IPage<SongVO> selectSongVOPage(Page<SongVO> page, @Param("query") SongQueryDTO queryDTO);

    /**
     * 根据专辑ID查询歌曲列表
     */
    List<SongVO> selectByAlbumId(Long albumId, Long userId);

    /**
     * 根据歌曲ID批量查询歌曲VO（包含歌手、曲风列表）
     */
    List<SongVO> selectSongVOBatchIds(List<Long> ids);

    /**
     * 根据歌单ID查询歌曲列表
     */
    List<SongVO> selectByPlaylistId(Long playlistId, Long userId);

    /**
     * 根据歌手ID查询歌曲列表
     */
    List<SongVO> selectBySingerId(@Param("singerId") Long singerId, @Param("userId") Long userId);

    /**
     * 随机分页查询歌曲列表（包含点赞状态）
     */
    IPage<SongVO> selectRandSongPage(Page<SongVO> page, Long userId);
}
