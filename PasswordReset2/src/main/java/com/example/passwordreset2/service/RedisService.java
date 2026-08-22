package com.example.passwordreset2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisService {

    @Autowired
    private RedisTemplate redisTemplate;


    public void saveRefreshToken(String email, String refreshToken) {
        redisTemplate.opsForValue().set(email, refreshToken);
    }


    public String getRefreshToken(String email) {
        String refreshToken = (String) redisTemplate.opsForValue().get(email);
        return refreshToken;
    }

    public void deleteRefreshToken(String email) {
        redisTemplate.delete(email);
    }

}
