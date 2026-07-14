package com.muse.musicserver.config;

import com.muse.commonbase.domain.Song;
import com.muse.musicserver.entity.Album;
import com.muse.musicserver.entity.Playlist;
import com.muse.musicserver.entity.Singer;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;

import java.util.Map;

@Slf4j
@Configuration
public class ElasticsearchIndexConfig {

    @Resource
    private ElasticsearchOperations elasticsearchOperations;

    private static final Map<String, Class<?>> INDEX_ENTITY_MAP = Map.of(
            "song", Song.class,
            "singer", Singer.class,
            "album", Album.class,
            "playlist", Playlist.class
    );

    @PostConstruct
    public void initIndexes() {
        INDEX_ENTITY_MAP.forEach((name, entityClass) -> createIndexIfNotExists(name, entityClass));
        log.info("Elasticsearch 索引初始化完成");
    }

    private void createIndexIfNotExists(String indexName, Class<?> entityClass) {
        IndexOperations indexOps = elasticsearchOperations.indexOps(entityClass);
        if (!indexOps.exists()) {
            indexOps.createWithMapping();
            log.info("创建ES索引: {} (带 mapping)", indexName);
        } else {
            log.info("ES索引已存在: {}", indexName);
        }
    }
}
