package com.jeequan.jeepay.mgr.service;

import com.anji.captcha.service.CaptchaCacheService;
import com.jeequan.jeepay.core.cache.RedisUtil;

public class MyRedisCaptchaCacheService implements CaptchaCacheService {
    @Override
    public void set(String key, String value, long expiresInSeconds) {
        RedisUtil.set(key, value, expiresInSeconds);
    }

    @Override
    public boolean exists(String key) {
        return RedisUtil.hasKey(key);
    }

    @Override
    public void delete(String key) {
        RedisUtil.del(key);
    }

    @Override
    public String get(String key) {
        return RedisUtil.getObject(key, String.class);
    }

    @Override
    public String type() {
        return "myRedis";
    }
}

