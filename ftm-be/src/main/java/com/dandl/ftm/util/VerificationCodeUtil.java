package com.dandl.ftm.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;
import java.util.Random;

@Component
public class VerificationCodeUtil {

    @Autowired
    private StringRedisTemplate redisTemplate;

    private final Random random = new Random();

    public String generateAndSave(String email) {
        String code = String.format("%06d", random.nextInt(1_000_000));
        String key = buildKey(email);
        // 60 seconds TTL
        redisTemplate.opsForValue().set(key, code, 60, TimeUnit.SECONDS);
        return code;
    }

    public boolean verify(String email, String code) {
        String key = buildKey(email);
        String stored = redisTemplate.opsForValue().get(key);
        return stored != null && stored.equals(code);
    }

    public void delete(String email) {
        redisTemplate.delete(buildKey(email));
    }

    private String buildKey(String email) {
        return "ftm:verif:" + email;
    }
}
