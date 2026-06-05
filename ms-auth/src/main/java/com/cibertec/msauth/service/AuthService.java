package com.cibertec.msauth.service;

import com.cibertec.msauth.dto.AuthResponse;
import com.cibertec.msauth.dto.LoginRequest;
import com.cibertec.msauth.dto.RegisterRequest;
import com.cibertec.msauth.entity.User;

public interface AuthService {
    User register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    void logout(Integer userId);
    AuthResponse refresh(String refreshToken);
    boolean authorize(String token, String route, String method);
}
