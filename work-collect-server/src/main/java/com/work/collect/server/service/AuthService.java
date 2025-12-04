package com.work.collect.server.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class AuthService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private static final String REDIS_KEY_ADMIN = "bot:collect_admin";

    public void setAdmin(Long userId){
        redisTemplate.opsForSet().add(REDIS_KEY_ADMIN,userId.toString());
    }

    public boolean isAdmin(Long userId){
        return Boolean.TRUE
                .equals(redisTemplate.opsForSet().isMember(REDIS_KEY_ADMIN, String.valueOf(userId)));
    }
}
