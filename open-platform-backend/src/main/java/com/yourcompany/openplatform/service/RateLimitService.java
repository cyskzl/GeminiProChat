package com.yourcompany.openplatform.service;

import com.google.common.util.concurrent.RateLimiter;
import com.yourcompany.openplatform.entity.ApiKey;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 限流服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RateLimitService {

    private final RedisTemplate<String, String> redisTemplate;
    
    // 内存限流器缓存
    private final ConcurrentHashMap<String, RateLimiter> rateLimiters = new ConcurrentHashMap<>();

    /**
     * 检查是否超过速率限制（每分钟）
     */
    public boolean checkRateLimit(ApiKey apiKey) {
        String key = apiKey.getApiKey();
        RateLimiter rateLimiter = rateLimiters.computeIfAbsent(key, k -> {
            // 每分钟限制次数转换为每秒限制次数
            double permitsPerSecond = apiKey.getRateLimit() / 60.0;
            return RateLimiter.create(permitsPerSecond);
        });
        
        return rateLimiter.tryAcquire(100, TimeUnit.MILLISECONDS);
    }

    /**
     * 检查每日配额
     */
    public boolean checkDailyQuota(ApiKey apiKey) {
        String key = buildDailyQuotaKey(apiKey.getApiKey());
        String countStr = redisTemplate.opsForValue().get(key);
        int currentCount = countStr != null ? Integer.parseInt(countStr) : 0;
        
        if (currentCount >= apiKey.getDailyQuota()) {
            log.warn("Daily quota exceeded for API key: {}", apiKey.getApiKey());
            return false;
        }
        
        return true;
    }

    /**
     * 增加每日使用次数
     */
    public void incrementDailyUsage(String apiKey) {
        String key = buildDailyQuotaKey(apiKey);
        Long count = redisTemplate.opsForValue().increment(key);
        
        // 第一次记录时设置过期时间为当天结束
        if (count != null && count == 1) {
            redisTemplate.expire(key, Duration.ofDays(1));
        }
    }

    /**
     * 获取今日已使用次数
     */
    public int getDailyUsage(String apiKey) {
        String key = buildDailyQuotaKey(apiKey);
        String countStr = redisTemplate.opsForValue().get(key);
        return countStr != null ? Integer.parseInt(countStr) : 0;
    }

    /**
     * 构建每日配额Redis键
     */
    private String buildDailyQuotaKey(String apiKey) {
        String date = LocalDate.now().toString();
        return "api:quota:" + apiKey + ":" + date;
    }

    /**
     * 清除限流器缓存（用于配置更新）
     */
    public void clearRateLimiter(String apiKey) {
        rateLimiters.remove(apiKey);
    }
}
