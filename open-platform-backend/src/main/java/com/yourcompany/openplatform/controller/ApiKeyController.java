package com.yourcompany.openplatform.controller;

import com.yourcompany.openplatform.entity.ApiKey;
import com.yourcompany.openplatform.service.ApiKeyService;
import com.yourcompany.openplatform.service.RateLimitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * API Key 管理控制器
 */
@RestController
@RequestMapping("/admin/api-keys")
@RequiredArgsConstructor
public class ApiKeyController {

    private final ApiKeyService apiKeyService;
    private final RateLimitService rateLimitService;

    /**
     * 为应用生成 API Key
     */
    @PostMapping("/generate/{applicationId}")
    public ResponseEntity<?> generateApiKey(@PathVariable Long applicationId) {
        try {
            ApiKey apiKey = apiKeyService.generateApiKey(applicationId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("apiKey", apiKey.getApiKey());
            response.put("apiSecret", apiKey.getApiSecret());
            response.put("rateLimit", apiKey.getRateLimit());
            response.put("dailyQuota", apiKey.getDailyQuota());
            response.put("message", "Please save your API Secret, it won't be shown again!");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * 获取应用的所有 API Key
     */
    @GetMapping("/application/{applicationId}")
    public ResponseEntity<?> getApiKeys(@PathVariable Long applicationId) {
        List<ApiKey> apiKeys = apiKeyService.getApiKeysByApplication(applicationId);
        
        List<Map<String, Object>> keyList = apiKeys.stream()
                .map(key -> {
                    Map<String, Object> keyMap = new HashMap<>();
                    keyMap.put("id", key.getId());
                    keyMap.put("apiKey", key.getApiKey());
                    // 不返回 secret
                    keyMap.put("rateLimit", key.getRateLimit());
                    keyMap.put("dailyQuota", key.getDailyQuota());
                    keyMap.put("status", key.getStatus());
                    keyMap.put("expiredAt", key.getExpiredAt());
                    keyMap.put("createdAt", key.getCreatedAt());
                    
                    // 获取今日使用情况
                    int dailyUsage = rateLimitService.getDailyUsage(key.getApiKey());
                    keyMap.put("dailyUsage", dailyUsage);
                    keyMap.put("dailyRemaining", key.getDailyQuota() - dailyUsage);
                    
                    return keyMap;
                })
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(Map.of("apiKeys", keyList));
    }

    /**
     * 吊销 API Key
     */
    @PutMapping("/{id}/revoke")
    public ResponseEntity<?> revokeApiKey(@PathVariable Long id) {
        try {
            apiKeyService.revokeApiKey(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "API Key revoked"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
