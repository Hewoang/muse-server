package com.muse.musicserver.service;

import com.muse.commonbase.domain.Song;
import com.muse.musicserver.dto.SearchResult;
import com.muse.musicserver.entity.Album;
import com.muse.musicserver.entity.Playlist;
import com.muse.musicserver.entity.Singer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SearchService {

    Page<Song> searchSongs(String keyword, Pageable pageable);

    Page<Singer> searchSingers(String keyword, Pageable pageable);

    Page<Album> searchAlbums(String keyword, Pageable pageable);

    Page<Playlist> searchPlaylists(String keyword, Pageable pageable);

    SearchResult searchAll(String keyword, int size);

    SearchResult searchSuggest(String keyword, int size);

    void syncSongToES(Long songId);

    void syncSingerToES(Long singerId);

    void syncAlbumToES(Long albumId);

    void syncPlaylistToES(Long playlistId);

    void deleteSongFromES(Long songId);

    void deleteSingerFromES(Long singerId);

    void deleteAlbumFromES(Long albumId);

    void deletePlaylistFromES(Long playlistId);

    void syncAllSongs();

    void syncAllSingers();

    void syncAllAlbums();

    void syncAllPlaylists();
}
