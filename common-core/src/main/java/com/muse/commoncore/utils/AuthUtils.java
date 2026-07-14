package com.muse.commoncore.utils;

import com.muse.commonbase.domain.LoginUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class AuthUtils {

    /**
     * 获取Security容器中的认证用户对象
     * @return
     */
    public static LoginUser getLoginUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (LoginUser) authentication.getPrincipal();
    }
}
