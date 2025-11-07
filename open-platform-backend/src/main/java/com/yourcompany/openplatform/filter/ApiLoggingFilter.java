package com.yourcompany.openplatform.filter;

import com.yourcompany.openplatform.entity.ApiCallLog;
import com.yourcompany.openplatform.repository.ApiCallLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

/**
 * API 调用日志过滤器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ApiLoggingFilter implements GlobalFilter, Ordered {

    private final ApiCallLogRepository apiCallLogRepository;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        long startTime = System.currentTimeMillis();

        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            try {
                ServerHttpResponse response = exchange.getResponse();
                long endTime = System.currentTimeMillis();
                int responseTime = (int) (endTime - startTime);

                // 异步记录日志
                logApiCall(request, response, responseTime);
            } catch (Exception e) {
                log.error("Error logging API call", e);
            }
        }));
    }

    private void logApiCall(ServerHttpRequest request, ServerHttpResponse response, int responseTime) {
        String apiKey = request.getHeaders().getFirst("X-API-Key");
        if (apiKey == null) {
            return; // 没有API Key的请求不记录
        }

        ApiCallLog callLog = new ApiCallLog();
        callLog.setApiKeyId(null); // 需要从API Key查询ID
        callLog.setEndpoint(request.getPath().value());
        callLog.setMethod(request.getMethod().name());
        callLog.setStatusCode(response.getStatusCode() != null ? response.getStatusCode().value() : 0);
        callLog.setResponseTime(responseTime);
        callLog.setRequestIp(getClientIp(request));
        callLog.setUserAgent(request.getHeaders().getFirst("User-Agent"));
        callLog.setCreatedAt(LocalDateTime.now());

        // 异步保存到数据库
        try {
            apiCallLogRepository.save(callLog);
        } catch (Exception e) {
            log.error("Failed to save API call log", e);
        }
    }

    private String getClientIp(ServerHttpRequest request) {
        String ip = request.getHeaders().getFirst("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getHeaders().getFirst("X-Real-IP");
        }
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddress() != null ? 
                    request.getRemoteAddress().getAddress().getHostAddress() : "";
        }
        return ip;
    }

    @Override
    public int getOrder() {
        return -50; // 在认证之后执行
    }
}
