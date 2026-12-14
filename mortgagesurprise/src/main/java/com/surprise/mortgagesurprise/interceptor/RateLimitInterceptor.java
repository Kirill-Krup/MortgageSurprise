package com.surprise.mortgagesurprise.interceptor;

import com.surprise.mortgagesurprise.dto.ErrorCode;
import tools.jackson.databind.ObjectMapper;
import com.surprise.mortgagesurprise.security.CustomUserDetails;
import com.surprise.mortgagesurprise.service.RateLimiterRedisService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Slf4j
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private final RateLimiterRedisService rateLimiterService;
    private final ObjectMapper objectMapper;

    @Value("${app.rate-limit.enabled:true}")
    private boolean rateLimitEnabled = true;

    @Value("${app.rate-limit.bypass-header:X-Load-Test-Bypass}")
    private String bypassHeader = "X-Load-Test-Bypass";

    @Value("${app.rate-limit.bypass-token:}")
    private String bypassToken = "";

    @Autowired
    public RateLimitInterceptor(RateLimiterRedisService rateLimiterService, ObjectMapper objectMapper) {
        this.rateLimiterService = rateLimiterService;
        this.objectMapper = objectMapper;
    }

    RateLimitInterceptor(RateLimiterRedisService rateLimiterService,
                         ObjectMapper objectMapper,
                         boolean rateLimitEnabled,
                         String bypassHeader,
                         String bypassToken) {
        this.rateLimiterService = rateLimiterService;
        this.objectMapper = objectMapper;
        this.rateLimitEnabled = rateLimitEnabled;
        this.bypassHeader = bypassHeader;
        this.bypassToken = bypassToken;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        if (!rateLimitEnabled || isBypassAuthorized(request)) {
            return true;
        }

        String clientIdentifier = getClientIdentifier(request);
        boolean allowed = rateLimiterService.allowRequest(clientIdentifier, "calculate");

        if (!allowed) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");

            var pd = ProblemDetail.forStatusAndDetail(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Rate limit exceeded. Please try again later."
            );
            pd.setTitle(HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase());
            pd.setInstance(URI.create(request.getRequestURI()));
            pd.setProperty("code", ErrorCode.RATE_LIMIT_EXCEEDED.name());

            response.getWriter().write(objectMapper.writeValueAsString(pd));
            return false;
        }

        return true;
    }

    private boolean isBypassAuthorized(HttpServletRequest request) {
        if (!StringUtils.hasText(bypassToken) || !StringUtils.hasText(bypassHeader)) {
            return false;
        }
        String headerValue = request.getHeader(bypassHeader);
        if (!StringUtils.hasText(headerValue)) {
            return false;
        }
        return MessageDigest.isEqual(
                bypassToken.getBytes(StandardCharsets.UTF_8),
                headerValue.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String getClientIdentifier(HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            return "user:" + userDetails.getId();
        }

        return "ip:" + request.getRemoteAddr();
    }
}
