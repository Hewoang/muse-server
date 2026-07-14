package com.muse.musicserver.service;

import com.muse.commonbase.result.Result;
import com.muse.musicserver.entity.Singer;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface SingerService {

    /**
     * 添加歌手
     */
    Result addSinger(Singer singer);

    /**
     * 删除歌手
     */
    Result deleteSinger(Long singerId);

    /**
     * 批量删除歌手
     */
    Result batchDeleteSingers(List<Long> ids);

    /**
     * 更新歌手
     */
    Result updateSinger(Singer singer);

    /**
     * 根据ID查询歌手
     */
    Result getSingerById(Long singerId);

    /**
     * 分页查询歌手
     */
    Result getSingerPage(Integer pageNum, Integer pageSize, String name);

    /**
     * 查询所有歌手
     */
    Result getAllSinger();
}
