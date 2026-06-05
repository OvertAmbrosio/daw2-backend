package com.cibertec.msauth.service;

import com.cibertec.msauth.config.JwtProvider;
import com.cibertec.msauth.dto.AuthResponse;
import com.cibertec.msauth.dto.LoginRequest;
import com.cibertec.msauth.dto.RegisterRequest;
import com.cibertec.msauth.entity.Permission;
import com.cibertec.msauth.entity.User;
import com.cibertec.msauth.repository.PermissionRepository;
import com.cibertec.msauth.repository.UserRepository;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.AntPathMatcher;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "auth.provider", havingValue = "local", matchIfMissing = true)
public class LocalAuthServiceImpl implements AuthService {
    private final UserRepository userRepository;

    private final PermissionRepository permissionRepository;

    private final TokenService tokenService;

    private final JwtProvider jwtProvider;

    private final PasswordEncoder passwordEncoder;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    public User register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new UsernameNotFoundException("El correo ya existe");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setActive(true);

        if (request.getPermissionId() != null) {
            Permission permission = permissionRepository.findById(request.getPermissionId())
                    .orElseThrow(() -> new RuntimeException("El permiso con ID " + request.getPermissionId() + " no existe."));
            user.setPermission(permission);
        } else {
            user.setPermission(null);
        }

        return userRepository.save(user);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Credenciales incorrectos"));

        if (!user.getActive()) {
            throw new RuntimeException("El usuario está inactivo.");
        }

        if (user.getPermission() == null) {
            throw new RuntimeException("El usuario no tiene ningún rol o permiso asignado en el sistema.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Credenciales incorrectos");
        }

        String roleName = user.getPermission().getName();

        String accessToken = jwtProvider.generateAccessToken(
                user.getId(),
                user.getPermission().getId(),
                user.getFullName(),
                user.getEmail(),
                roleName
        );

        String refreshToken = jwtProvider.generateRefreshToken(user.getId());

        tokenService.saveToken(user.getId(), accessToken, 15); // Expira en 15 mins
        tokenService.saveRefreshToken(user.getId(), refreshToken, 60); // Expira en 1 hora

        return AuthResponse.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(roleName)
                .build();
    }

    @Override
    public void logout(Integer userId) {
        tokenService.deleteTokens(userId);
    }

    @Override
    public AuthResponse refresh(String refreshToken) {
        if (!jwtProvider.validateToken(refreshToken)) {
            throw new RuntimeException("Token incorrecto");
        }

        Claims claims = jwtProvider.getClaimsFromToken(refreshToken);
        String email = claims.getSubject();
        Integer userId = claims.get("userId", Integer.class);

        String savedRefreshToken = tokenService.getRefreshToken(userId);

        if (savedRefreshToken == null || !savedRefreshToken.equals(refreshToken)) {
            throw new RuntimeException("Token incorrecto");
        }

        User user = userRepository.findById(userId).orElseThrow(
                () -> new RuntimeException("Usuario no encontrado")
        );

        String roleName = user.getPermission().getName();
        String newAccessToken = jwtProvider.generateAccessToken(
                user.getId(),
                user.getPermission().getId(),
                user.getFullName(),
                user.getEmail(),
                roleName
        );

        String newRefreshToken = jwtProvider.generateRefreshToken(userId);

        tokenService.saveToken(user.getId(), newAccessToken, 15);
        tokenService.saveRefreshToken(user.getId(), newRefreshToken, 60);

        return AuthResponse.builder()
                .token(newAccessToken)
                .refreshToken(newRefreshToken)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(roleName)
                .build();
    }

    @Override
    public boolean authorize(String token, String route, String method) {
        if (!jwtProvider.validateToken(token)) {
            return false;
        }

        Claims claims = jwtProvider.getClaimsFromToken(token);
        Integer userId = claims.get("userId", Integer.class);

        String activeToken = tokenService.getToken(userId);
        if (activeToken == null || !activeToken.equals(token)) {
            return false;
        }

        return userRepository.findById(userId)
                .map(user -> user.getActive()
                        && user.getPermission() != null
                        && user.getPermission().getRoutes().stream()
                        .anyMatch(r -> pathMatcher.match(r.getRoute(), route)
                                && r.getMethod().equalsIgnoreCase(method)))
                .orElse(false);
    }
}
