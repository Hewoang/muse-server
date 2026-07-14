package com.muse.commoncore.dto;

import com.muse.commonbase.domain.Menu;
import com.muse.commonbase.domain.User;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class UserInfo {

    private User user;

    private String role;

    private List<Menu> menus;


}
