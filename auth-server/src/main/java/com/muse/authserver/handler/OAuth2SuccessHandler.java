package com.muse.authserver.handler;

import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Value("${oauth2.frontend-url}")
    private String frontendUrl;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        Long userId = (Long) oAuth2User.getAttributes().get("localUserId");
        String username = (String) oAuth2User.getAttributes().get("localUsername");

        String code = UUID.randomUUID().toString();

        Map<String, Object> session = new HashMap<>();
        session.put("userId", userId);
        session.put("username", username);

        stringRedisTemplate.opsForValue()
                .set("OAUTH_CODE:" + code, JSONUtil.toJsonStr(session), 60, TimeUnit.SECONDS);

        getRedirectStrategy().sendRedirect(request, response,
                frontendUrl + "/oauth2/callback?code=" + code);

        clearAuthenticationAttributes(request);
    }
}
