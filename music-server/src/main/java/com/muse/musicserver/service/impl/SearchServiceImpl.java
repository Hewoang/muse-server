package com.muse.musicserver.service.impl;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchPhraseQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MultiMatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.PrefixQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.muse.commonbase.domain.Song;
import com.muse.musicserver.dto.SearchResult;
import com.muse.musicserver.entity.Album;
import com.muse.musicserver.entity.Playlist;
import com.muse.musicserver.entity.Singer;
import com.muse.musicserver.es.repository.*;
import com.muse.musicserver.mapper.*;
import com.muse.musicserver.service.SearchService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.highlight.Highlight;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightField;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightParameters;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class SearchServiceImpl implements SearchService {

    @Resource
    private SongSearchRepository songSearchRepository;

    @Resource
    private SingerSearchRepository singerSearchRepository;

    @Resource
    private AlbumSearchRepository albumSearchRepository;

    @Resource
    private PlaylistSearchRepository playlistSearchRepository;

    @Resource
    private ElasticsearchOperations elasticsearchOperations;

    @Resource
    private SongMapper songMapper;

    @Resource
    private AlbumMapper albumMapper;

    @Resource
    private SingerMapper singerMapper;

    @Resource
    private PlaylistMapper playlistMapper;

    @Resource
    private ArtistSongMapper artistSongMapper;

    @Resource
    private SongGenresMapper songGenresMapper;

    @Resource
    private LikeRecordMapper likeRecordMapper;

    @Resource
    private ExternalUserMapper externalUserMapper;


    @Override
    public Page<Song> searchSongs(String keyword, Pageable pageable) {
        Query phraseQuery = MatchPhraseQuery.of(m -> m
                .field("name")
                .query(keyword)
        )._toQuery();

        Query multiMatchQuery = MultiMatchQuery.of(m -> m
                .query(keyword)
                .fields(List.of(
                        "name^3",
                        "artist^2",
                        "album^2",
                        "genre"
                ))
                .minimumShouldMatch("75%")
        )._toQuery();

        Query query = BoolQuery.of(b -> b
                .should(phraseQuery)
                .should(multiMatchQuery)
                .minimumShouldMatch("1")
        )._toQuery();

        HighlightParameters parameters = HighlightParameters.builder()
                .withPreTags("<span class=\"text-emerald-500 font-semibold\">")
                .withPostTags("</span>")
                .build();

        Highlight highlight = new Highlight(parameters, List.of(new HighlightField("name")));

        HighlightQuery highlightQuery = new HighlightQuery(highlight, null);

        NativeQuery nativeQuery = NativeQuery.builder()
                .withQuery(query)
                .withPageable(pageable)
                .withHighlightQuery(highlightQuery)
                .build();

        SearchHits<Song> searchHits = elasticsearchOperations.search(nativeQuery, Song.class);
        List<Song> content = searchHits.getSearchHits().stream()
                .map(hit -> {
                    Song song = hit.getContent();
                    Map<String, List<String>> hl = hit.getHighlightFields();
                    if (hl.containsKey("name") && !hl.get("name").isEmpty()) {
                        song.setHighlightedName(hl.get("name").get(0));
                    }
                    return song;
                })
                .toList();
        return new PageImpl<>(content, pageable, searchHits.getTotalHits());
    }

    @Override
    public Page<Singer> searchSingers(String keyword, Pageable pageable) {
        Query query = MultiMatchQuery.of(m -> m
                .query(keyword)
                .fields(List.of(
                        "name^3",
                        "introduction"
                ))
        )._toQuery();

        HighlightParameters parameters = HighlightParameters.builder()
                .withPreTags("<span class=\"text-emerald-500 font-semibold\">")
                .withPostTags("</span>")
                .build();

        Highlight highlight = new Highlight(parameters, List.of(new HighlightField("name")));

        HighlightQuery highlightQuery = new HighlightQuery(highlight, null);

        NativeQuery nativeQuery = NativeQuery.builder()
                .withQuery(query)
                .withPageable(pageable)
                .withHighlightQuery(highlightQuery)
                .build();

        SearchHits<Singer> searchHits = elasticsearchOperations.search(nativeQuery, Singer.class);
        List<Singer> content = searchHits.getSearchHits().stream()
                .map(hit -> {
                    Singer singer = hit.getContent();
                    Map<String, List<String>> hl = hit.getHighlightFields();
                    if (hl.containsKey("name") && !hl.get("name").isEmpty()) {
                        singer.setHighlightedName(hl.get("name").get(0));
                    }
                    return singer;
                })
                .toList();
        return new PageImpl<>(content, pageable, searchHits.getTotalHits());
    }

    @Override
    public Page<Album> searchAlbums(String keyword, Pageable pageable) {
        Query query = MultiMatchQuery.of(m -> m
                .query(keyword)
                .fields(List.of(
                        "title^3",
                        "description",
                        "artist^2"
                ))
        )._toQuery();

        HighlightParameters parameters = HighlightParameters.builder()
                .withPreTags("<span class=\"text-emerald-500 font-semibold\">")
                .withPostTags("</span>")
                .build();

        Highlight highlight = new Highlight(parameters, List.of(new HighlightField("title")));

        HighlightQuery highlightQuery = new HighlightQuery(highlight, null);

        NativeQuery nativeQuery = NativeQuery.builder()
                .withQuery(query)
                .withPageable(pageable)
                .withHighlightQuery(highlightQuery)
                .build();

        SearchHits<Album> searchHits = elasticsearchOperations.search(nativeQuery, Album.class);
        List<Album> content = searchHits.getSearchHits().stream()
                .map(hit -> {
                    Album album = hit.getContent();
                    Map<String, List<String>> hl = hit.getHighlightFields();
                    if (hl.containsKey("title") && !hl.get("title").isEmpty()) {
                        album.setHighlightedTitle(hl.get("title").get(0));
                    }
                    return album;
                })
                .toList();
        return new PageImpl<>(content, pageable, searchHits.getTotalHits());
    }

    @Override
    public Page<Playlist> searchPlaylists(String keyword, Pageable pageable) {
        Query query = MultiMatchQuery.of(m -> m
                .query(keyword)
                .fields(List.of(
                        "title^3",
                        "description",
                        "userName"
                ))
        )._toQuery();

        HighlightParameters parameters = HighlightParameters.builder()
                .withPreTags("<span class=\"text-emerald-500 font-semibold\">")
                .withPostTags("</span>")
                .build();

        Highlight highlight = new Highlight(parameters, List.of(new HighlightField("title")));

        HighlightQuery highlightQuery = new HighlightQuery(highlight, null);

        NativeQuery nativeQuery = NativeQuery.builder()
                .withQuery(query)
                .withPageable(pageable)
                .withHighlightQuery(highlightQuery)
                .build();

        SearchHits<Playlist> searchHits = elasticsearchOperations.search(nativeQuery, Playlist.class);
        List<Playlist> content = searchHits.getSearchHits().stream()
                .map(hit -> {
                    Playlist playlist = hit.getContent();
                    Map<String, List<String>> hl = hit.getHighlightFields();
                    if (hl.containsKey("title") && !hl.get("title").isEmpty()) {
                        playlist.setHighlightedTitle(hl.get("title").get(0));
                    }
                    return playlist;
                })
                .toList();
        return new PageImpl<>(content, pageable, searchHits.getTotalHits());
    }

    @Override
    public SearchResult searchAll(String keyword, int size) {
        SearchResult result = new SearchResult();
        Pageable pageable = PageRequest.of(0, size);

        result.setSongs(searchSongs(keyword, pageable).getContent());
        result.setSingers(searchSingers(keyword, pageable).getContent());
        result.setAlbums(searchAlbums(keyword, pageable).getContent());
        result.setPlaylists(searchPlaylists(keyword, pageable).getContent());

        return result;
    }

    @Override
    public SearchResult searchSuggest(String keyword, int size) {
        SearchResult result = new SearchResult();
        Pageable pageable = PageRequest.of(0, size);

        result.setSongs(searchSuggestSongs(keyword, pageable));
        result.setSingers(searchSuggestSingers(keyword, pageable));
        result.setAlbums(searchSuggestAlbums(keyword, pageable));
        result.setPlaylists(searchSuggestPlaylists(keyword, pageable));

        return result;
    }

    private List<Song> searchSuggestSongs(String keyword, Pageable pageable) {
        Query query = PrefixQuery.of(m -> m
                .field("name.keyword")
                .value(keyword)
        )._toQuery();

        NativeQuery nativeQuery = NativeQuery.builder()
                .withQuery(query)
                .withPageable(pageable)
                .build();

        return elasticsearchOperations.search(nativeQuery, Song.class).getSearchHits().stream()
                .map(SearchHit::getContent)
                .toList();
    }

    private List<Singer> searchSuggestSingers(String keyword, Pageable pageable) {
        Query query = PrefixQuery.of(m -> m
                .field("name.keyword")
                .value(keyword)
        )._toQuery();

        NativeQuery nativeQuery = NativeQuery.builder()
                .withQuery(query)
                .withPageable(pageable)
                .build();

        return elasticsearchOperations.search(nativeQuery, Singer.class).getSearchHits().stream()
                .map(SearchHit::getContent)
                .toList();
    }

    private List<Album> searchSuggestAlbums(String keyword, Pageable pageable) {
        Query query = PrefixQuery.of(m -> m
                .field("title.keyword")
                .value(keyword)
        )._toQuery();

        NativeQuery nativeQuery = NativeQuery.builder()
                .withQuery(query)
                .withPageable(pageable)
                .build();

        return elasticsearchOperations.search(nativeQuery, Album.class).getSearchHits().stream()
                .map(SearchHit::getContent)
                .toList();
    }

    private List<Playlist> searchSuggestPlaylists(String keyword, Pageable pageable) {
        Query query = PrefixQuery.of(m -> m
                .field("title.keyword")
                .value(keyword)
        )._toQuery();

        NativeQuery nativeQuery = NativeQuery.builder()
                .withQuery(query)
                .withPageable(pageable)
                .build();

        return elasticsearchOperations.search(nativeQuery, Playlist.class).getSearchHits().stream()
                .map(SearchHit::getContent)
                .toList();
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncSongToES(Long songId) {
        Song song = songMapper.selectById(songId);
        if (song == null) {
            log.warn("歌曲不存在: {}", songId);
            return;
        }

        fillSongExtraFields(song);
        songSearchRepository.save(song);
        log.info("歌曲 {} 同步到ES完成", songId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncSingerToES(Long singerId) {
        Singer singer = singerMapper.selectById(singerId);
        if (singer == null) {
            log.warn("歌手不存在: {}", singerId);
            return;
        }

        fillSingerExtraFields(singer);
        singerSearchRepository.save(singer);
        log.info("歌手 {} 同步到ES完成", singerId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncAlbumToES(Long albumId) {
        Album album = albumMapper.selectById(albumId);
        if (album == null) {
            log.warn("专辑不存在: {}", albumId);
            return;
        }

        fillAlbumExtraFields(album);
        albumSearchRepository.save(album);
        log.info("专辑 {} 同步到ES完成", albumId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncPlaylistToES(Long playlistId) {
        Playlist playlist = playlistMapper.selectById(playlistId);
        if (playlist == null) {
            log.warn("歌单不存在: {}", playlistId);
            return;
        }

        fillPlaylistExtraFields(playlist);
        playlistSearchRepository.save(playlist);
        log.info("歌单 {} 同步到ES完成", playlistId);
    }


    @Override
    public void deleteSongFromES(Long songId) {
        songSearchRepository.deleteById(songId);
        log.info("歌曲 {} 从ES删除", songId);
    }

    @Override
    public void deleteSingerFromES(Long singerId) {
        singerSearchRepository.deleteById(singerId);
        log.info("歌手 {} 从ES删除", singerId);
    }

    @Override
    public void deleteAlbumFromES(Long albumId) {
        albumSearchRepository.deleteById(albumId);
        log.info("专辑 {} 从ES删除", albumId);
    }

    @Override
    public void deletePlaylistFromES(Long playlistId) {
        playlistSearchRepository.deleteById(playlistId);
        log.info("歌单 {} 从ES删除", playlistId);
    }


    @Override
    public void syncAllSongs() {
        List<Song> allSongs = songMapper.selectList(null);
        for (Song song : allSongs) {
            fillSongExtraFields(song);
        }
        songSearchRepository.saveAll(allSongs);
        log.info("全量歌曲同步到ES完成，共 {} 条", allSongs.size());
    }

    @Override
    public void syncAllSingers() {
        List<Singer> allSingers = singerMapper.selectList(null);
        for (Singer singer : allSingers) {
            fillSingerExtraFields(singer);
        }
        singerSearchRepository.saveAll(allSingers);
        log.info("全量歌手同步到ES完成，共 {} 条", allSingers.size());
    }

    @Override
    public void syncAllAlbums() {
        List<Album> allAlbums = albumMapper.selectList(null);
        for (Album album : allAlbums) {
            fillAlbumExtraFields(album);
        }
        albumSearchRepository.saveAll(allAlbums);
        log.info("全量专辑同步到ES完成，共 {} 条", allAlbums.size());
    }

    @Override
    public void syncAllPlaylists() {
        List<Playlist> allPlaylists = playlistMapper.selectList(null);
        for (Playlist playlist : allPlaylists) {
            fillPlaylistExtraFields(playlist);
        }
        playlistSearchRepository.saveAll(allPlaylists);
        log.info("全量歌单同步到ES完成，共 {} 条", allPlaylists.size());
    }


    private void fillSongExtraFields(Song song) {
        List<String> artistNames = artistSongMapper.selectArtistNamesBySongId(song.getId());
        song.setArtist(artistNames.isEmpty() ? "" : String.join("、", artistNames));

        List<String> genreNames = songGenresMapper.selectGenreNamesBySongId(song.getId());
        song.setGenre(genreNames.isEmpty() ? "" : String.join("、", genreNames));

        if (song.getAlbumId() != null) {
            Album album = albumMapper.selectById(song.getAlbumId());
            if (album != null) {
                song.setAlbum(album.getTitle());
            }
        }

        Long likeCount = likeRecordMapper.selectLikeCount(song.getId(), 0);
        song.setLikeCount(likeCount != null ? likeCount.intValue() : 0);
    }

    private void fillSingerExtraFields(Singer singer) {
        Integer songCount = artistSongMapper.countByArtistId(singer.getId());
        singer.setSongCount(songCount != null ? songCount : 0);
    }

    private void fillAlbumExtraFields(Album album) {
        String singerNames = albumMapper.selectSingerNamesByAlbumId(album.getId());
        album.setArtist(singerNames != null ? singerNames : "");

        Integer songCount = albumMapper.selectSongCountByAlbumId(album.getId());
        album.setSongCount(songCount != null ? songCount : 0);

        if (album.getCover() == null || album.getCover().isEmpty()) {
            String firstSongCover = albumMapper.selectFirstSongCoverByAlbumId(album.getId());
            if (firstSongCover != null && !firstSongCover.isEmpty()) {
                album.setCover(firstSongCover);
            }
        }
    }

    private void fillPlaylistExtraFields(Playlist playlist) {
        String userName = externalUserMapper.selectUsernameByUserId(playlist.getUserId());
        playlist.setUserName(userName != null ? userName : "");

        Integer songCount = playlistMapper.selectSongCountByPlaylistId(playlist.getId());
        playlist.setSongCount(songCount != null ? songCount : 0);

        Long likeCount = likeRecordMapper.selectLikeCount(playlist.getId(), 1);
        playlist.setLikeCount(likeCount != null ? likeCount.intValue() : 0);
    }
}
