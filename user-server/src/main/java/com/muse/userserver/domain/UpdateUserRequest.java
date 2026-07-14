package com.muse.userserver.domain;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class UpdateUserRequest {

    private Long userId;
    private String username;
    private String email;
    private String monicker;
    private String avatar;
    private String password;
    private Integer status;
    private Integer role;
}
