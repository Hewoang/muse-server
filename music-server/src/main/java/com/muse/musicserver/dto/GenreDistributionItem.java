package com.muse.musicserver.dto;

import lombok.Data;

@Data
public class GenreDistributionItem {
    private Long genreId;
    private String genreName;
    private Integer songCount;
}
