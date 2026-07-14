package com.muse.musicserver.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AddSongRequest {

    @NotBlank(message = "歌曲名称不能为空")
    private String name;

    private String album;

    private String albumCover;

    private String albumDescription;

    private String artist;

    private String genre;

    private String duration;

    private String cover;

    @NotBlank(message = "音频文件不能为空")
    private String audio;

    private String lyrics;

    private LocalDate releaseTime;
}
