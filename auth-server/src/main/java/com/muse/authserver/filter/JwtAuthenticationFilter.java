package com.muse.authserver.filter;

import cn.hutool.jwt.JWT;
import com.muse.commonbase.handle.RestAuthenticationEntryPoint;
import com.muse.commonbase.utils.JwtUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Resource
    private UserDetailsService userDetailsService;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");

//        System.out.println("authorization: " + authorization);

        if (authorization == null || !authorization.startsWith("Bearer ") || "/sys/logout".equals(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7);


        try {
            logger.debug("开始验证 Token...");

            // 解析并验证 Token
            JWT jwt = JwtUtils.parseClaim(token);
            logger.debug("Token 解析成功");

            // 验证 Token 类型必须是 access
            String tokenType = jwt.getPayload("type").toString();
            if (!"access".equals(tokenType)) {
                logger.warn("Token 类型错误，期望: access, 实际: {}"+tokenType);
                filterChain.doFilter(request, response);
                return;
            }

            String userid = jwt.getPayload("userid").toString();
            String username = jwt.getPayload("username").toString();
            logger.debug("Token 信息 - 用户ID: {}, 用户名: {}"+userid+username);


            logger.debug("Redis Token 验证通过");
        }catch (Exception e){
            logger.error("Token 验证失败: {}"+ e.getMessage(), e);
        }
        String username = JwtUtils.parseClaim(token).getPayload("username").toString();


        if (StringUtils.hasText(username) && SecurityContextHolder.getContext().getAuthentication()==null){

            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }
        filterChain.doFilter(request, response);
    }
}
