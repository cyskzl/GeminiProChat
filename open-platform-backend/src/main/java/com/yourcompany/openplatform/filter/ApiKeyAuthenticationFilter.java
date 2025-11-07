package com.yourcompany.openplatform.filter;

import com.yourcompany.openplatform.entity.ApiKey;
import com.yourcompany.openplatform.service.ApiKeyService;
import com.yourcompany.openplatform.service.RateLimitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Optional;

/**
 * API Key 认证过滤器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ApiKeyAuthenticationFilter implements GlobalFilter, Ordered {

    private final ApiKeyService apiKeyService;
    private final RateLimitService rateLimitService;
    
    private static final String API_KEY_HEADER = "X-API-Key";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();
        
        // 跳过管理接口和健康检查
        if (path.startsWith("/admin/") || path.startsWith("/actuator/")) {
            return chain.filter(exchange);
        }

        // 获取 API Key
        String apiKeyValue = request.getHeaders().getFirst(API_KEY_HEADER);
        if (apiKeyValue == null || apiKeyValue.isEmpty()) {
            log.warn("Missing API Key in request to: {}", path);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        // 验证 API Key
        Optional<ApiKey> apiKeyOpt = apiKeyService.validateApiKey(apiKeyValue);
        if (apiKeyOpt.isEmpty()) {
            log.warn("Invalid API Key: {}", apiKeyValue);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        ApiKey apiKey = apiKeyOpt.get();

        // 检查每日配额
        if (!rateLimitService.checkDailyQuota(apiKey)) {
            log.warn("Daily quota exceeded for API Key: {}", apiKeyValue);
            exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            exchange.getResponse().getHeaders().add("X-RateLimit-Remaining", "0");
            return exchange.getResponse().setComplete();
        }

        // 检查速率限制
        if (!rateLimitService.checkRateLimit(apiKey)) {
            log.warn("Rate limit exceeded for API Key: {}", apiKeyValue);
            exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            return exchange.getResponse().setComplete();
        }

        // 增加使用计数
        rateLimitService.incrementDailyUsage(apiKeyValue);

        // 在请求头中添加应用信息供后端使用
        ServerHttpRequest modifiedRequest = request.mutate()
                .header("X-App-Id", apiKey.getApplication().getId().toString())
                .header("X-Developer-Id", apiKey.getApplication().getDeveloper().getId().toString())
                .build();

        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }

    @Override
    public int getOrder() {
        return -100; // 优先级高，先执行认证
    }
}
