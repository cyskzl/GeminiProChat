package com.yourcompany.openplatform.repository;

import com.yourcompany.openplatform.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    
    List<Application> findByDeveloperId(Long developerId);
}
