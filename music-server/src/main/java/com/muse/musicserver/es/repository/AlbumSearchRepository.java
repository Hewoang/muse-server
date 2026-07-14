package com.muse.musicserver.es.repository;

import com.muse.musicserver.entity.Album;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AlbumSearchRepository extends ElasticsearchRepository<Album, Long> {
}
