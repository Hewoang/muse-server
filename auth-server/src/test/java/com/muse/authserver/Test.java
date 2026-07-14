package com.muse.authserver;

import cn.hutool.jwt.JWT;
import com.muse.commonbase.domain.LoginUser;
import com.muse.commonbase.utils.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;

public class Test {
    private static final Logger log = LoggerFactory.getLogger(Test.class);

    public static void main(String[] args) {
//        HashMap hashMap = new HashMap();
//        hashMap.put("userName","muse");
//        String token = JwtUtils.createToken(hashMap);
//
//        JWT jwt = JWTUtil.parseToken(token);
//        System.out.println(jwt.getPayload().getClaim("userName"));
//        try {
//            JWT jwt = JwtUtils.parseClaim("eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJpYXQiOjE3NzI2NDc2NTEsImV4cCI6MTc3MjY1MTI1MSwidXNlck5hbWUiOiIxMjMifQ.pp8VTGr9ULRd5AlZWR0Pzt-Aqxd322IShDJpolFzahc");
//
//            System.out.println(jwt.getPayload().getClaim("username"));
//        } catch (Exception e) {
//            log.error("token解析失败",e);
//        }
        //LoginUser principal = (LoginUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        //System.out.println(principal.getAuthorities());

    }
}
