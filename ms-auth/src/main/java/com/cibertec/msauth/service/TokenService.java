package com.cibertec.msauth.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class TokenService {
    private static final String TOKEN_PREFIX = "USER:TOKEN:";
    private static final String REFFRESH_TOKEN_PREFIX = "USER:REFRESH_TOKEN:";

    @Autowired
    private StringRedisTemplate redisTemplate;

    public void saveToken(Integer userId, String token, long expirationInMinutes) {
        String key = TOKEN_PREFIX  + userId;
        redisTemplate.opsForValue().set(key, token, expirationInMinutes, TimeUnit.MINUTES);
    }

    public void saveRefreshToken(Integer userId, String refreshToken, long expirationInMinutes) {
        String key = REFFRESH_TOKEN_PREFIX  + userId;
        redisTemplate.opsForValue().set(key, refreshToken, expirationInMinutes, TimeUnit.MINUTES);
    }

    public String getToken(Integer userId) {
        return redisTemplate.opsForValue().get(TOKEN_PREFIX + userId);
    }

    public String getRefreshToken(Integer userId) {
        return redisTemplate.opsForValue().get(REFFRESH_TOKEN_PREFIX + userId);
    }

    public void deleteTokens(Integer userId) {
        redisTemplate.delete(TOKEN_PREFIX + userId);
        redisTemplate.delete(REFFRESH_TOKEN_PREFIX + userId);
    }
}
