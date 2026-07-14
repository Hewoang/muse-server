package com.muse.authserver.service;

import com.muse.authserver.dto.LoginRequest;
import com.muse.commonbase.result.Result;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    Result login(LoginRequest loginRequest);
    Result logout(String token);
    Result refreshToken(String refreshToken);

    Result exchangeOAuthCode(String code);

    Result test();
}
