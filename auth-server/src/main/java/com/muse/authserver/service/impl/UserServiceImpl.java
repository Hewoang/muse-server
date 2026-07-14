package com.muse.authserver.service.impl;

import cn.hutool.json.JSONUtil;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import cn.hutool.jwt.signers.JWTSignerUtil;
import com.muse.authserver.dto.LoginRequest;
import com.muse.commonbase.domain.LoginUser;
import com.muse.authserver.mapper.UserMapper;
import com.muse.authserver.service.UserService;
import com.muse.commonbase.utils.JwtUtils;
import com.muse.commonbase.constant.MessageConstant;
import com.muse.commonbase.domain.User;
import com.muse.commonbase.result.Result;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.muse.commonbase.utils.JwtUtils.TOKEN_TYPE_REFRESH;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    @Resource
    private AuthenticationManager authenticationManager;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserDetailsService userDetailsService;

    @Override
    public Result login(LoginRequest loginRequest) {
        // 获取用户名和密码
        // 使用AuthenticationManager进行认证
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        // 认证没通过，给出对应的提示
        if (Objects.isNull(authentication)) {
            return Result.error(MessageConstant.LOGIN + MessageConstant.FAILED);
        }

        // 认证通过，使用username生成jwt
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        String username = loginUser.getUsername();
        Long userid = loginUser.getUserid();
        HashMap<String, Object> claims = new HashMap<>();
        claims.put("username", username);
        claims.put("userid", userid);
        // 生成 Access Token 和 Refresh Token
        String accessToken = JwtUtils.createAccessToken(claims);
        String refreshToken = JwtUtils.createRefreshToken(claims);

        // 把token存入redis，userid作为key
        stringRedisTemplate.opsForValue().set("ACCESS_TOKEN:" + userid, accessToken, 15, TimeUnit.MINUTES);
        stringRedisTemplate.opsForValue().set("REFRESH_TOKEN:" + userid, refreshToken, 7, TimeUnit.DAYS);

        // 存储用户信息
        stringRedisTemplate.opsForValue().set("USER_INFO:" + userid, JSONUtil.toJsonStr(loginUser));

        // 构建返回结果
        Map<String, Object> tokenMap = new HashMap<>();
        tokenMap.put("accessToken", accessToken);
        tokenMap.put("refreshToken", refreshToken);
        tokenMap.put("expiresIn", 900); // 15分钟，单位秒

        log.info("用户登录成功，用户ID: {}", userid);
        // 把token响应给前端
        return Result.success(MessageConstant.LOGIN + MessageConstant.SUCCESS, tokenMap);
    }

    @Override
    public Result logout(String authToken) {
        // 处理空 Token 或格式错误的情况
        if (authToken == null || !authToken.startsWith("Bearer ")) {
            return Result.success(MessageConstant.LOGOUT + MessageConstant.SUCCESS);
        }

        String token = authToken.substring(7);
//        String username = null;
        Long userid;
        
        try {
            JWT jwt = JWTUtil.parseToken(token);
            userid = Long.valueOf(jwt.getPayload("userid").toString());
        } catch (Exception e) {
            // Token 解析失败，说明已经过期或无效，直接返回成功
            log.info("Token 解析失败，但仍执行登出操作");
            return Result.success(MessageConstant.LOGOUT + MessageConstant.SUCCESS);
        }

        // 删除 Redis 中的 Token 和用户信息
        Boolean deleteAccessToken = stringRedisTemplate.delete("ACCESS_TOKEN:" + userid);
        Boolean deleteRefreshToken = stringRedisTemplate.delete("REFRESH_TOKEN:" + userid);
        Boolean deleteUserInfo = stringRedisTemplate.delete("USER_INFO:" + userid);

        log.info("用户登出，用户ID: {}, 删除结果: access={}, refresh={}, userinfo={}", 
                userid, deleteAccessToken, deleteRefreshToken, deleteUserInfo);
        
        return Result.success(MessageConstant.LOGOUT + MessageConstant.SUCCESS);
    }

    @Override
    public Result refreshToken(String refreshToken) {
        if (!StringUtils.hasText(refreshToken)) {
            return Result.error("Refresh Token 不能为空");
        }

        Long userid;
        String username;
        try {
            JWT jwt = JWTUtil.parseToken(refreshToken);
            boolean validate = jwt.setSigner(JWTSignerUtil.hs256("musemusic".getBytes())).validate(0);
            
            if (!validate) {
                return Result.error("Refresh Token 无效或已过期");
            }

            String tokenType = jwt.getPayload("type").toString();
            if (!TOKEN_TYPE_REFRESH.equals(tokenType)) {
                return Result.error("无效的 Token 类型");
            }
            
            userid = Long.valueOf(jwt.getPayload("userid").toString());
            username = jwt.getPayload("username").toString();
        } catch (Exception e) {
            log.error("Refresh Token 解析失败: {}", e.getMessage());
            return Result.error("Refresh Token 无效或已过期");
        }

        // 验证 Redis 中的 Refresh Token 是否匹配
        String storedRefreshToken = stringRedisTemplate.opsForValue().get("REFRESH_TOKEN:" + userid);
        if (!StringUtils.hasText(storedRefreshToken) || !storedRefreshToken.equals(refreshToken)) {
            log.warn("Refresh Token 不匹配或已失效，用户ID: {}", userid);
            return Result.error("Refresh Token 已失效，请重新登录");
        }

        HashMap<String, Object> claims = new HashMap<>();
        claims.put("username", username);
        claims.put("userid", userid);

        // 生成新的 Access Token 和 Refresh Token
        String newAccessToken = JwtUtils.createAccessToken(claims);
        String newRefreshToken = JwtUtils.createRefreshToken(claims);

        // 更新 Redis 中的 Token
        stringRedisTemplate.opsForValue().set("ACCESS_TOKEN:" + userid, newAccessToken, 15, TimeUnit.MINUTES);
        stringRedisTemplate.opsForValue().set("REFRESH_TOKEN:" + userid, newRefreshToken, 7, TimeUnit.DAYS);

        // 构建返回结果
        Map<String, Object> tokenMap = new HashMap<>();
        tokenMap.put("accessToken", newAccessToken);
        tokenMap.put("refreshToken", newRefreshToken);
        tokenMap.put("expiresIn", 900); // 15分钟，单位秒

        log.info("Token 刷新成功，用户ID: {}", userid);
        return Result.success("Token 刷新成功", tokenMap);
    }

    @Override
    public Result exchangeOAuthCode(String code) {
        if (!StringUtils.hasText(code)) {
            return Result.error("授权码不能为空");
        }

        String key = "OAUTH_CODE:" + code;
        String sessionJson = stringRedisTemplate.opsForValue().get(key);
        if (!StringUtils.hasText(sessionJson)) {
            return Result.error("授权码无效或已过期");
        }

        stringRedisTemplate.delete(key);

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> session = JSONUtil.toBean(sessionJson, Map.class);
            Long userId = Long.valueOf(session.get("userId").toString());
            String username = session.get("username").toString();

            Map<String, Object> claims = new HashMap<>();
            claims.put("username", username);
            claims.put("userid", userId);

            String accessToken = JwtUtils.createAccessToken(claims);
            String refreshToken = JwtUtils.createRefreshToken(claims);

            stringRedisTemplate.opsForValue()
                    .set("ACCESS_TOKEN:" + userId, accessToken, 15, TimeUnit.MINUTES);
            stringRedisTemplate.opsForValue()
                    .set("REFRESH_TOKEN:" + userId, refreshToken, 7, TimeUnit.DAYS);

            LoginUser loginUser = (LoginUser) userDetailsService.loadUserByUsername(username);
            stringRedisTemplate.opsForValue()
                    .set("USER_INFO:" + userId, JSONUtil.toJsonStr(loginUser));

            Map<String, Object> tokenMap = new HashMap<>();
            tokenMap.put("accessToken", accessToken);
            tokenMap.put("refreshToken", refreshToken);
            tokenMap.put("expiresIn", 900);

            log.info("OAuth2 code 兑换成功，用户ID: {}", userId);
            return Result.success("OAuth2 登录成功", tokenMap);
        } catch (Exception e) {
            log.error("OAuth2 code 兑换失败: {}", e.getMessage(), e);
            return Result.error("授权码兑换失败");
        }
    }

    @Override
    public Result test() {

//        Set<String> perms = userMapper.selectPermsById(4L);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        LoginUser principal = (LoginUser) authentication.getPrincipal();
        Collection<? extends GrantedAuthority> authorities = principal.getAuthorities();


        // 将权限信息转换为字符串列表
//        List<String> authorityList = authorities.stream()
//                .map(GrantedAuthority::getAuthority)
//                .collect(Collectors.toList());

        return Result.success(authorities);
    }

}
