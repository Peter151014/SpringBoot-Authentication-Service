package com.example.passwordreset2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class BlackList {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    public void blacklist(String token){
        stringRedisTemplate.opsForValue().set(token,"BLACKLIST", Duration.ofMinutes(5));
    }

    public boolean isBlacklist(String token){
        return stringRedisTemplate.hasKey(token);
    }
}
