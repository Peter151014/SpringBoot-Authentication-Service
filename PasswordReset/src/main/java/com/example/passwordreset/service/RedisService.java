package com.example.passwordreset.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RedisService {

    @Autowired
    private RedisTemplate redisTemplate;

    public void saveRefreshToken(String email,String refreshToken){
        redisTemplate.opsForValue().set(email,refreshToken, Duration.ofDays(7));
    }

    public String getRefreshToken(String email){
        return (String)redisTemplate.opsForValue().get(email);
    }

    public void deleteRefreshToken(String email){
        redisTemplate.delete(email);
    }
}
