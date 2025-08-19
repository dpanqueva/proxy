package com.dapb.proxy.config;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class ResilienceRateLimiterConfig {

    @Bean("pokeProxy")
    public RateLimiter pokeProxy(){
        RateLimiterConfig config = RateLimiterConfig.custom()
                .timeoutDuration(Duration.ofMillis(500))
                .limitRefreshPeriod(Duration.ofMinutes(1))
                .limitForPeriod(5)
                .build();
        return RateLimiter.of("pokeProxy", config);
    }
}
