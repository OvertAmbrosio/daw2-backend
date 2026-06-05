package com.cibertec.orpanel.controller;

import com.cibertec.orpanel.integration.auth.AuthClient;
import com.cibertec.orpanel.integration.auth.dto.AuthResponse;
import com.cibertec.orpanel.integration.auth.dto.LoginRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthClient authClient;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        AuthResponse response = authClient.login(request);
        return ResponseEntity.ok(response);
    }
}
