package com.muse.musicserver.dto;

import com.muse.commonbase.domain.Song;
import com.muse.musicserver.entity.Album;
import com.muse.musicserver.entity.Playlist;
import com.muse.musicserver.entity.Singer;
import lombok.Data;

import java.util.List;

@Data
public class SearchResult {
    private List<Song> songs;
    private List<Singer> singers;
    private List<Album> albums;
    private List<Playlist> playlists;
}
