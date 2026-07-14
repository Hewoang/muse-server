package com.muse.musicserver.es.repository;

import com.muse.musicserver.entity.Singer;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SingerSearchRepository extends ElasticsearchRepository<Singer, Long> {
}
