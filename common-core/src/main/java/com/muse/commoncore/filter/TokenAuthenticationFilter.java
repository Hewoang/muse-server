package com.muse.commoncore.filter;

import cn.hutool.json.JSONUtil;
import cn.hutool.jwt.JWT;
import com.muse.commonbase.domain.LoginUser;
import com.muse.commonbase.utils.JwtUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class TokenAuthenticationFilter extends OncePerRequestFilter {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");

        if (authorization == null || !authorization.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7);

        if (StringUtils.hasText(token)){
            // TODO token 续签

            String userid = JwtUtils.parseClaim(token).getPayload("userid").toString();

            String userJson = stringRedisTemplate.opsForValue().get("USER_INFO:" + userid);
            if (userJson == null) {
                filterChain.doFilter(request, response);
                return;
            }

            LoginUser user = JSONUtil.toBean(userJson, LoginUser.class);


            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
            // 将认证用户放入当前模块的上下文
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }
        filterChain.doFilter(request, response);
    }
}
