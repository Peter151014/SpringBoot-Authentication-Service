package com.example.passwordreset.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class BlackList {

    @Autowired
    private StringRedisTemplate redisTemplate;

    public void blackList(String token){
        redisTemplate.opsForValue().set(token, "BLACKLISTED", Duration.ofMinutes(30));
    }

    public boolean isBlackListed(String token){
        return redisTemplate.hasKey(token);
    }
}
