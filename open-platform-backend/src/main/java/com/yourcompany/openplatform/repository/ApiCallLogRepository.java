package com.yourcompany.openplatform.repository;

import com.yourcompany.openplatform.entity.ApiCallLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ApiCallLogRepository extends JpaRepository<ApiCallLog, Long> {
    
    List<ApiCallLog> findByApiKeyId(Long apiKeyId);
    
    @Query("SELECT COUNT(l) FROM ApiCallLog l WHERE l.apiKeyId = :apiKeyId AND l.createdAt >= :startTime")
    long countByApiKeyIdAndCreatedAtAfter(Long apiKeyId, LocalDateTime startTime);
    
    @Query("SELECT l FROM ApiCallLog l WHERE l.apiKeyId = :apiKeyId AND l.createdAt BETWEEN :startTime AND :endTime")
    List<ApiCallLog> findByApiKeyIdAndTimeRange(Long apiKeyId, LocalDateTime startTime, LocalDateTime endTime);
}
