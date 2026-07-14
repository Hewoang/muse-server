package com.muse.musicserver.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.muse.commonbase.result.Result;
import com.muse.musicserver.entity.Genres;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface GenresService {

    /**
     * 添加曲风
     */
    Result addGenres(Genres genres);

    /**
     * 删除曲风
     */
    Result deleteGenres(Integer genresId);

    /**
     * 更新曲风
     */
    Result updateGenres(Genres genres);

    /**
     * 根据ID查询曲风
     */
    Result getGenresById(Integer genresId);

    /**
     * 分页查询曲风
     */
    Result getGenresPage(Integer pageNum, Integer pageSize);

    /**
     * 批量删除曲风
     */
    Result batchDeleteGenres(List<Integer> ids);

    /**
     * 查询所有曲风
     */
    Result getAllGenres();
}
