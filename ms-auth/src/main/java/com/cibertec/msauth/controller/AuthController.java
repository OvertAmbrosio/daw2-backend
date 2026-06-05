package com.cibertec.msauth.controller;

import com.cibertec.msauth.config.JwtProvider;
import com.cibertec.msauth.dto.AuthResponse;
import com.cibertec.msauth.dto.LoginRequest;
import com.cibertec.msauth.dto.RegisterRequest;
import com.cibertec.msauth.entity.User;
import com.cibertec.msauth.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthService authService;

    @Autowired
    private JwtProvider jwtProvider;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            User registeredUser = authService.register(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(registeredUser);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            AuthResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestParam("refreshToken") String refreshToken) {
        try {
            AuthResponse response = authService.refresh(refreshToken);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String tokenHeader) {
        try {
            if (tokenHeader != null && tokenHeader.startsWith("Bearer ")) {
                String token = tokenHeader.substring(7);
                if (jwtProvider.validateToken(token)) {
                    Integer userId = jwtProvider.getClaimsFromToken(token).get("userId", Integer.class);
                    authService.logout(userId);
                    return ResponseEntity.ok("Cierre de sesión exitoso.");
                }
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Token inválido.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/validate")
    public ResponseEntity<Boolean> validate(
            @RequestHeader("Authorization") String tokenHeader,
            @RequestParam("route") String route,
            @RequestParam("method") String method) {

        if (tokenHeader != null && tokenHeader.startsWith("Bearer ")) {
            String token = tokenHeader.substring(7);
            boolean isAuthorized = authService.authorize(token, route, method);
            return ResponseEntity.ok(isAuthorized);
        }

        return ResponseEntity.ok(false); // Retorna falso si no se envía la cabecera correcta
    }
}
