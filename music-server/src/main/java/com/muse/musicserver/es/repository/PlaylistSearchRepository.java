package com.muse.musicserver.es.repository;

import com.muse.musicserver.entity.Playlist;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlaylistSearchRepository extends ElasticsearchRepository<Playlist, Long> {
}
