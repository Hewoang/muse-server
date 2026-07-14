package com.muse.authserver.controller;

import cn.hutool.json.JSONUtil;
import com.muse.authserver.dto.LoginRequest;
import com.muse.authserver.service.UserService;
import com.muse.commonbase.domain.LoginUser;
import com.muse.commonbase.result.Result;
import jakarta.annotation.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/sys")
public class AuthController {

    @Resource
    private UserService userService;


    @PostMapping("/login")
    public Result login(@RequestBody LoginRequest loginRequest) {
        return userService.login(loginRequest);
    }

    @PostMapping("/logout")
    public Result logout(@RequestHeader("Authorization") String authToken) {
        return userService.logout(authToken);
    }

    @PostMapping("/refresh")
    public Result refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        return userService.refreshToken(refreshToken);
    }

    @PostMapping("/oauth/exchange")
    public Result exchangeOAuthCode(@RequestBody Map<String, String> request) {
        String code = request.get("code");
        return userService.exchangeOAuthCode(code);
    }

    @GetMapping("/test")
    public Result test() {


//        return Result.success(authorityList);

        return userService.test();

    }
}