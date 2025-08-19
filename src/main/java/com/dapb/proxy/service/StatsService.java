package com.dapb.proxy.service;

import reactor.core.publisher.Mono;

public interface StatsService {

    Mono<Void> recordRequest(String ip, String path, int status);
}
