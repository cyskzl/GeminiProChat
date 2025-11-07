package com.yourcompany.openplatform.controller;

import com.yourcompany.openplatform.dto.CreateApplicationRequest;
import com.yourcompany.openplatform.entity.Application;
import com.yourcompany.openplatform.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 应用管理控制器
 */
@RestController
@RequestMapping("/admin/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    /**
     * 创建应用
     */
    @PostMapping
    public ResponseEntity<?> createApplication(@Valid @RequestBody CreateApplicationRequest request) {
        try {
            Application application = applicationService.createApplication(
                    request.getDeveloperId(),
                    request.getAppName(),
                    request.getAppDescription(),
                    request.getAppType()
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("applicationId", application.getId());
            response.put("appName", application.getAppName());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * 获取开发者的所有应用
     */
    @GetMapping("/developer/{developerId}")
    public ResponseEntity<?> getApplicationsByDeveloper(@PathVariable Long developerId) {
        List<Application> applications = applicationService.getApplicationsByDeveloper(developerId);
        
        List<Map<String, Object>> appList = applications.stream()
                .map(app -> {
                    Map<String, Object> appMap = new HashMap<>();
                    appMap.put("id", app.getId());
                    appMap.put("appName", app.getAppName());
                    appMap.put("appDescription", app.getAppDescription());
                    appMap.put("appType", app.getAppType());
                    appMap.put("status", app.getStatus());
                    appMap.put("createdAt", app.getCreatedAt());
                    return appMap;
                })
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(Map.of("applications", appList));
    }

    /**
     * 删除应用
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteApplication(@PathVariable Long id) {
        try {
            applicationService.deleteApplication(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Application deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
