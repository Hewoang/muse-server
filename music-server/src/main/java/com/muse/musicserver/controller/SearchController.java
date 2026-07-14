package com.muse.musicserver.controller;

import com.muse.commonbase.domain.Song;
import com.muse.commonbase.result.Result;
import com.muse.musicserver.dto.SearchResult;
import com.muse.musicserver.entity.Album;
import com.muse.musicserver.entity.Playlist;
import com.muse.musicserver.entity.Singer;
import com.muse.musicserver.service.SearchService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/search")
public class SearchController {

    @Resource
    private SearchService searchService;

    @GetMapping("/songs")
    public Result<Page<Song>> searchSongs(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Song> result = searchService.searchSongs(keyword, pageable);
        return Result.success(result);
    }

    @GetMapping("/singers")
    public Result<Page<Singer>> searchSingers(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Singer> result = searchService.searchSingers(keyword, pageable);
        return Result.success(result);
    }

    @GetMapping("/albums")
    public Result<Page<Album>> searchAlbums(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Album> result = searchService.searchAlbums(keyword, pageable);
        return Result.success(result);
    }

    @GetMapping("/playlists")
    public Result<Page<Playlist>> searchPlaylists(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Playlist> result = searchService.searchPlaylists(keyword, pageable);
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result<SearchResult> searchAll(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "10") int size) {

        SearchResult result = searchService.searchAll(keyword, size);
        return Result.success(result);
    }

    @GetMapping("/suggest")
    public Result<SearchResult> searchSuggest(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "5") int size) {

        SearchResult result = searchService.searchSuggest(keyword, size);
        return Result.success(result);
    }


    @PostMapping("/sync/song/{id}")
    public Result<Void> syncSong(@PathVariable Long id) {
        searchService.syncSongToES(id);
        return Result.success();
    }

    @PostMapping("/sync/singer/{id}")
    public Result<Void> syncSinger(@PathVariable Long id) {
        searchService.syncSingerToES(id);
        return Result.success();
    }

    @PostMapping("/sync/album/{id}")
    public Result<Void> syncAlbum(@PathVariable Long id) {
        searchService.syncAlbumToES(id);
        return Result.success();
    }

    @PostMapping("/sync/playlist/{id}")
    public Result<Void> syncPlaylist(@PathVariable Long id) {
        searchService.syncPlaylistToES(id);
        return Result.success();
    }

    @PostMapping("/syncAll")
    public Result<Void> syncAll() {
        log.info("开始全量同步到ES...");
        searchService.syncAllSongs();
        searchService.syncAllSingers();
        searchService.syncAllAlbums();
        searchService.syncAllPlaylists();
        log.info("全量同步到ES完成");
        return Result.success();
    }
}
