package com.dapb.proxy.service;

import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Service
public class StatsServiceImpl implements StatsService {

    private final ReactiveStringRedisTemplate redis;

    public StatsServiceImpl(ReactiveStringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public Mono<Void> recordRequest(String ip, String path, int status) {
        String minute = String.valueOf(Instant.now().getEpochSecond() / 60);
        return Mono.when(
                redis.opsForHash().increment("stats:total","requests",1),
                redis.opsForHash().increment("stats:status",String.valueOf(status),1),
                redis.opsForHash().increment("stats:ip",ip,1),
                redis.opsForHash().increment("stats:path",path,1),
                redis.opsForHash().increment("stats:ip_path",ip+"|"+path,1),
                redis.opsForHash().increment("stats:min"+minute,"requests",1)
        ).then();
    }
}
