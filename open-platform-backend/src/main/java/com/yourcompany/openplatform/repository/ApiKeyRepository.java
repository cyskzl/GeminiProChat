package com.yourcompany.openplatform.repository;

import com.yourcompany.openplatform.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {
    
    Optional<ApiKey> findByApiKey(String apiKey);
    
    List<ApiKey> findByApplicationId(Long applicationId);
    
    boolean existsByApiKey(String apiKey);
}
