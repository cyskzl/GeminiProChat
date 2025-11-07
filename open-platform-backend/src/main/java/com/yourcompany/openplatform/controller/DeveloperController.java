package com.yourcompany.openplatform.controller;

import com.yourcompany.openplatform.dto.DeveloperRegisterRequest;
import com.yourcompany.openplatform.dto.LoginRequest;
import com.yourcompany.openplatform.entity.Developer;
import com.yourcompany.openplatform.service.DeveloperService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 开发者控制器
 */
@RestController
@RequestMapping("/admin/developers")
@RequiredArgsConstructor
public class DeveloperController {

    private final DeveloperService developerService;

    /**
     * 开发者注册
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody DeveloperRegisterRequest request) {
        try {
            Developer developer = developerService.register(
                    request.getUsername(),
                    request.getEmail(),
                    request.getPassword(),
                    request.getCompanyName()
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Registration successful");
            response.put("developerId", developer.getId());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * 开发者登录
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        return developerService.authenticate(request.getUsername(), request.getPassword())
                .map(developer -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("developerId", developer.getId());
                    response.put("username", developer.getUsername());
                    response.put("email", developer.getEmail());
                    response.put("status", developer.getStatus());
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.status(401).body(Map.of(
                        "success", false,
                        "message", "Invalid credentials"
                )));
    }

    /**
     * 获取开发者信息
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getDeveloper(@PathVariable Long id) {
        return developerService.getDeveloperById(id)
                .map(developer -> ResponseEntity.ok(Map.of(
                        "id", developer.getId(),
                        "username", developer.getUsername(),
                        "email", developer.getEmail(),
                        "companyName", developer.getCompanyName() != null ? developer.getCompanyName() : "",
                        "status", developer.getStatus(),
                        "createdAt", developer.getCreatedAt()
                )))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 激活开发者（管理员操作）
     */
    @PutMapping("/{id}/activate")
    public ResponseEntity<?> activate(@PathVariable Long id) {
        try {
            developerService.activate(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Developer activated"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * 暂停开发者（管理员操作）
     */
    @PutMapping("/{id}/suspend")
    public ResponseEntity<?> suspend(@PathVariable Long id) {
        try {
            developerService.suspend(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Developer suspended"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
