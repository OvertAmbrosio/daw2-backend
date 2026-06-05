package com.cibertec.orpanel.integration.auth;

import com.cibertec.orpanel.integration.auth.dto.AuthResponse;
import com.cibertec.orpanel.integration.auth.dto.LoginRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "ms-auth")
public interface AuthClient {

    @PostMapping("/api/auth/login")
    AuthResponse login(@RequestBody LoginRequest request);

    @GetMapping("/api/auth/validate")
    Boolean validate(
            @RequestHeader("Authorization") String tokenHeader,
            @RequestParam("route") String route,
            @RequestParam("method") String method
    );
}
