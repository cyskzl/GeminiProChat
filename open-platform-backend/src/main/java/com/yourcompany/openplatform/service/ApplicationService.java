package com.yourcompany.openplatform.service;

import com.yourcompany.openplatform.entity.Application;
import com.yourcompany.openplatform.entity.Developer;
import com.yourcompany.openplatform.repository.ApplicationRepository;
import com.yourcompany.openplatform.repository.DeveloperRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 应用服务
 */
@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final DeveloperRepository developerRepository;

    /**
     * 创建应用
     */
    @Transactional
    public Application createApplication(Long developerId, String appName, 
                                        String appDescription, Application.AppType appType) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new RuntimeException("Developer not found"));

        Application application = new Application();
        application.setDeveloper(developer);
        application.setAppName(appName);
        application.setAppDescription(appDescription);
        application.setAppType(appType);
        application.setStatus(Application.AppStatus.ACTIVE);

        return applicationRepository.save(application);
    }

    /**
     * 获取开发者的所有应用
     */
    public List<Application> getApplicationsByDeveloper(Long developerId) {
        return applicationRepository.findByDeveloperId(developerId);
    }

    /**
     * 删除应用
     */
    @Transactional
    public void deleteApplication(Long applicationId) {
        applicationRepository.deleteById(applicationId);
    }

    /**
     * 更新应用状态
     */
    @Transactional
    public void updateApplicationStatus(Long applicationId, Application.AppStatus status) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));
        application.setStatus(status);
        applicationRepository.save(application);
    }
}
