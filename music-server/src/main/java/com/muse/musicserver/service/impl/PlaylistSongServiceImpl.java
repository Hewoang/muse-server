package com.muse.musicserver.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.muse.musicserver.entity.PlaylistSong;
import com.muse.musicserver.mapper.PlaylistSongMapper;
import com.muse.musicserver.service.PlaylistSongService;
import org.springframework.stereotype.Service;

/**
 * 歌曲歌单关联 Service 实现类
 */
@Service
public class PlaylistSongServiceImpl extends ServiceImpl<PlaylistSongMapper, PlaylistSong> implements PlaylistSongService {
}
