package com.yourcompany.openplatform.service;

import com.yourcompany.openplatform.entity.ApiKey;
import com.yourcompany.openplatform.entity.Application;
import com.yourcompany.openplatform.repository.ApiKeyRepository;
import com.yourcompany.openplatform.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

/**
 * API Key 服务
 */
@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private final ApplicationRepository applicationRepository;
    private static final SecureRandom secureRandom = new SecureRandom();

    /**
     * 为应用生成 API Key
     */
    @Transactional
    public ApiKey generateApiKey(Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        ApiKey apiKey = new ApiKey();
        apiKey.setApplication(application);
        apiKey.setApiKey(generateRandomKey());
        apiKey.setApiSecret(generateRandomKey());
        apiKey.setStatus(ApiKey.KeyStatus.ACTIVE);
        
        return apiKeyRepository.save(apiKey);
    }

    /**
     * 验证 API Key
     */
    public Optional<ApiKey> validateApiKey(String apiKey) {
        return apiKeyRepository.findByApiKey(apiKey)
                .filter(key -> key.getStatus() == ApiKey.KeyStatus.ACTIVE)
                .filter(key -> key.getExpiredAt() == null || key.getExpiredAt().isAfter(LocalDateTime.now()));
    }

    /**
     * 吊销 API Key
     */
    @Transactional
    public void revokeApiKey(Long apiKeyId) {
        ApiKey apiKey = apiKeyRepository.findById(apiKeyId)
                .orElseThrow(() -> new RuntimeException("API Key not found"));
        apiKey.setStatus(ApiKey.KeyStatus.REVOKED);
        apiKeyRepository.save(apiKey);
    }

    /**
     * 获取应用的所有 API Key
     */
    public List<ApiKey> getApiKeysByApplication(Long applicationId) {
        return apiKeyRepository.findByApplicationId(applicationId);
    }

    /**
     * 生成随机密钥
     */
    private String generateRandomKey() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }
}
