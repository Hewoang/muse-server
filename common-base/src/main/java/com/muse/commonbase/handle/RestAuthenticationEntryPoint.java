package com.muse.commonbase.handle;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse.commonbase.constant.MessageConstant;
import com.muse.commonbase.result.Result;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Slf4j
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {

        log.warn("认证异常: {}", authException);
        // 设置响应状态码和内容类型
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        
        // 构建错误响应
        String message;
        if (authException instanceof BadCredentialsException) {
            message = MessageConstant.USERNAME + "或" + MessageConstant.PASSWORD + MessageConstant.ERROR;
        } else if (authException instanceof UsernameNotFoundException) {
            message = MessageConstant.USERNAME + MessageConstant.NOT_FOUND;
        } else if (authException instanceof AccountExpiredException) {
            message = MessageConstant.ACCOUNT_LOCKED;
        } else if (authException instanceof LockedException) {
            message = MessageConstant.ACCOUNT_LOCKED;
        } else if (authException instanceof DisabledException) {
            message = MessageConstant.USER_STATUS_INVALID;
        } else if (authException instanceof CredentialsExpiredException) {
            message = MessageConstant.SESSION_EXPIRED;
        } else {
            message = MessageConstant.NOT_LOGIN;
        }

        Result<Object> result = Result.error(message);
        // 写入响应
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
