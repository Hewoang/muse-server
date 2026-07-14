package com.muse.musicserver.es.repository;

import com.muse.commonbase.domain.Song;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SongSearchRepository extends ElasticsearchRepository<Song, Long> {
}
