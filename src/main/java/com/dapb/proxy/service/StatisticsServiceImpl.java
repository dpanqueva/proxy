package com.dapb.proxy.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
public class StatisticsServiceImpl implements StatisticsService {
    private final RedisTemplate<String, String> redisTemplate;

    public StatisticsServiceImpl(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void registerRequest(String ip, String path) {
        // Registrar estadísticas por IP y path
        String key = "stats:" + ip + ":" + path;
        redisTemplate.opsForValue().increment(key);

        // Mantener un contador global
        redisTemplate.opsForValue().increment("total_requests");
    }

    @Override
    public Map<String, Long> getStatisticsByIp(String ip) {
        Map<String, Long> stats = new HashMap<>();
        Set<String> keys = redisTemplate.keys("stats:" + ip + ":*");

        for (String key : keys) {
            stats.put(key.split(":")[2],
                    Long.parseLong(redisTemplate.opsForValue().get(key)));
        }
        return stats;
    }
}
