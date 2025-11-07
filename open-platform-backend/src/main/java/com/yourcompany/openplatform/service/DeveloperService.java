package com.yourcompany.openplatform.service;

import com.yourcompany.openplatform.entity.Developer;
import com.yourcompany.openplatform.repository.DeveloperRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 开发者服务
 */
@Service
@RequiredArgsConstructor
public class DeveloperService {

    private final DeveloperRepository developerRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * 注册新开发者
     */
    @Transactional
    public Developer register(String username, String email, String password, String companyName) {
        // 检查用户名和邮箱是否已存在
        if (developerRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (developerRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        Developer developer = new Developer();
        developer.setUsername(username);
        developer.setEmail(email);
        developer.setPasswordHash(passwordEncoder.encode(password));
        developer.setCompanyName(companyName);
        developer.setStatus(Developer.DeveloperStatus.PENDING);

        return developerRepository.save(developer);
    }

    /**
     * 验证登录
     */
    public Optional<Developer> authenticate(String username, String password) {
        Optional<Developer> developerOpt = developerRepository.findByUsername(username);
        if (developerOpt.isPresent()) {
            Developer developer = developerOpt.get();
            if (passwordEncoder.matches(password, developer.getPasswordHash())) {
                return Optional.of(developer);
            }
        }
        return Optional.empty();
    }

    /**
     * 激活开发者
     */
    @Transactional
    public void activate(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new RuntimeException("Developer not found"));
        developer.setStatus(Developer.DeveloperStatus.ACTIVE);
        developerRepository.save(developer);
    }

    /**
     * 暂停开发者
     */
    @Transactional
    public void suspend(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new RuntimeException("Developer not found"));
        developer.setStatus(Developer.DeveloperStatus.SUSPENDED);
        developerRepository.save(developer);
    }

    /**
     * 获取所有开发者
     */
    public List<Developer> getAllDevelopers() {
        return developerRepository.findAll();
    }

    /**
     * 根据ID获取开发者
     */
    public Optional<Developer> getDeveloperById(Long id) {
        return developerRepository.findById(id);
    }
}
