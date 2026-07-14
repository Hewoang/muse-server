package com.muse.commonbase.utils;

import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import cn.hutool.jwt.signers.JWTSigner;
import cn.hutool.jwt.signers.JWTSignerUtil;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 * 提供JWT的创建和解析功能
 */
public class JwtUtils {

    /**
     * JWT密钥
     */
    private static final String KEY = "musemusic";

    /**
     * 默认JWT算法
     */
    private static final JWTSigner SIGNER = JWTSignerUtil.hs256(KEY.getBytes());

    /**
     * Access Token 默认过期时间 15分钟
     */
    private static final long ACCESS_TOKEN_EXPIRE = 15 * 60 * 1000L;

    /**
     * Refresh Token 默认过期时间 7天
     */
    private static final long REFRESH_TOKEN_EXPIRE = 7 * 24 * 60 * 60 * 1000L;

    /**
     * Token 类型常量
     */
    public static final String TOKEN_TYPE_ACCESS = "access";
    public static final String TOKEN_TYPE_REFRESH = "refresh";

    /**
     * 生成JWT Token
     * @param claims
     * @param expire
     * @return
     */
    public static String createToken(Map<String, Object> claims, long expire) {
        if (claims == null) {
            claims = new HashMap<>();
        }

        // 设置签发时间和过期时间
        Date now = new Date();
        Date expireTime = new Date(now.getTime() + expire);

        // 创建JWT Builder
        JWT jwt = JWT.create()
                .setIssuedAt(new Date())  // 签发时间
                .setExpiresAt(expireTime);  // 过期时间
//                .setNotBefore(now);  // 生效时间（立即生效）

        // 添加自定义claims - 使用forEach简化循环
        claims.forEach(jwt::setPayload);

        // 使用HS256算法签名
//        JWTSigner signer = JWTSignerUtil.hs256(KEY.getBytes());

        return jwt.sign(SIGNER);
    }

    /**
     * 生成JWT Token（使用默认过期时间）
     *
     * @param claims 载荷数据
     * @return JWT Token
     */
    public static String createToken(Map<String, Object> claims) {
        return createToken(claims, ACCESS_TOKEN_EXPIRE);
    }

    /**
     * 生成 Access Token
     *
     * @param claims
     * @return Access Token
     */
    public static String createAccessToken(Map<String, Object> claims) {
        claims.put("type", TOKEN_TYPE_ACCESS);
        return createToken(claims, ACCESS_TOKEN_EXPIRE);
    }

    /**
     * 生成 Refresh Token
     *
     * @param claims
     * @return Refresh Token
     */
    public static String createRefreshToken(Map<String, Object> claims) {
        claims.put("type", TOKEN_TYPE_REFRESH);
        return createToken(claims, REFRESH_TOKEN_EXPIRE);
    }




    /**
     * 解析JWT Token
     * @param token
     * @return
     */
    public static JWT parseClaim(String token) {

        JWT jwt = JWTUtil.parseToken(token);
//        boolean validate = jwt.setSigner(SIGNER).validate(0);
        JWTSigner signer = JWTSignerUtil.hs256(KEY.getBytes());
        boolean validate = JWT.of(token).setSigner(signer).validate(0);
        if (!validate) {
            throw new RuntimeException("Token验证失败qwerqwe");
        }
        return jwt;
    }



}