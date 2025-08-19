package com.dapb.proxy.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RateLimitFilterConfig implements Filter {

    private final Map<String, AtomicInteger> requestCount = new java.util.concurrent.ConcurrentHashMap<>();
    private final int MAX_REQUESTS = 5;
    private final long TIME_WINDOW = 60000;
    private long windowStart = System.currentTimeMillis();

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        String clientIp = ((HttpServletRequest) servletRequest).getRemoteAddr();
        long currentTime = System.currentTimeMillis();

        if (currentTime - windowStart >= TIME_WINDOW) {
            windowStart = currentTime;
            requestCount.clear();
        }

        requestCount.putIfAbsent(clientIp, new AtomicInteger(0));
        int currentCount = requestCount.get(clientIp).incrementAndGet();

        if (currentCount > MAX_REQUESTS) {
            ((HttpServletResponse) servletResponse).setStatus(429);
            servletResponse.getWriter().write("Too many requests");
            return;
        }

        filterChain.doFilter(servletRequest, servletResponse);
    }
}
