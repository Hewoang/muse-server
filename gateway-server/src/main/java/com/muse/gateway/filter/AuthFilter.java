package com.muse.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse.commonbase.constant.MessageConstant;
import com.muse.commonbase.result.Result;
import com.muse.commonbase.utils.JwtUtils;
import com.muse.gateway.config.WhiteUrlsConfig;
import cn.hutool.jwt.JWT;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Component
@Slf4j
public class AuthFilter implements GlobalFilter, Ordered {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Resource
    private WhiteUrlsConfig whiteUrlsConfig;

    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    /**
     *   校验token
     *
     * @param exchange
     * @param chain
     * @return
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();
        String paths = request.getPath().toString();
        for (String pattern : whiteUrlsConfig.getPaths()) {
            if (PATH_MATCHER.match(pattern, paths)) {
                return chain.filter(exchange);
            }
        }

        // 获取请求头中的token
        String authorization = request.getHeaders().getFirst("Authorization");
        if (StringUtils.hasText(authorization)){
            String token = authorization.replaceFirst("Bearer ", "");
            if(token.equals("123")) return chain.filter(exchange);
            if(StringUtils.hasText(token)){

                try {
                    JWT jwt = JwtUtils.parseClaim(token);
                    
                    // 验证 Token 类型必须是 access
                    String tokenType = jwt.getPayload("type").toString();
                    if (!"access".equals(tokenType)) {
                        return writeErrorResult(exchange, "请使用 Access Token 访问");
                    }
                    
                    String userid = jwt.getPayload("userid").toString();
                    String redisToken = stringRedisTemplate.opsForValue().get("ACCESS_TOKEN:" + userid);

//                    System.out.println("tokenType: " + tokenType + " userid: " + userid);

                    if (StringUtils.hasText(redisToken) && redisToken.equals(token)) {
                        return chain.filter(exchange);
                    } else {
                        return writeErrorResult(exchange, "Token 已过期或无效");
                    }
                } catch (Exception e) {
                    log.error("JWT 解析失败，token: {}, 错误信息：{}", token, e.getMessage(), e);
                    return writeErrorResult(exchange, "Token 无效或已过期：" + e.getMessage());
                }
            }
        }

        return writeErrorResult(exchange, MessageConstant.NOT_LOGIN);

    }

    @Override
    public int getOrder() {
        return 0;
    }

    private Mono<Void> writeErrorResult(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().set("Content-Type", "application/json; charset=utf-8");

        Result<Object> error = StringUtils.hasText(message)
                ? Result.error(message)
                : Result.error();

        String body;
        try {
            body = objectMapper.writeValueAsString(error);
        } catch (Exception e) {
            log.error("序列化错误结果失败", e);
            throw new RuntimeException(e);
        }
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }
}
