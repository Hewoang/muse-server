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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 权限拒绝处理器
 * 处理用户已认证但权限不足的情况
 */
@Component
@Slf4j
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException, ServletException {

        log.warn("权限不足: {}", accessDeniedException.getMessage());

        // 设置响应状态码和内容类型
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        
        // 构建错误响应
        Result<Object> result = Result.error(MessageConstant.NO_PERMISSION);
        
        // 写入响应
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}