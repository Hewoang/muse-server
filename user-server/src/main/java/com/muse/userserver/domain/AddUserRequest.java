package com.muse.userserver.domain;

import lombok.Data;

@Data
public class AddUserRequest {
    private String username;
    private String password;
    private String email;
    private Integer role; // 额外字段
}
