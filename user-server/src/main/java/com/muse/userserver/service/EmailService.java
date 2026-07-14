package com.muse.userserver.service;

public interface EmailService {
    void sendVerificationCode(String email, String code, String purpose);

    void saveCode(String email, String code, String prefix);

    String getCode(String email, String prefix);

    void deleteCode(String email, String prefix);
}
