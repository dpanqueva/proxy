package com.dapb.proxy.controller;

import com.dapb.proxy.service.StatsService;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.reactor.ratelimiter.operator.RateLimiterOperator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.function.Supplier;

@RestController
public class ProxyController {

    private final WebClient webClient = WebClient.create("https://pokepai.co/api/v2");
    private final RateLimiter pokeProxyLimiter;
    private final StatsService statsService;

    @Autowired
    public ProxyController(@Qualifier("pokeProxy") RateLimiter pokeProxyLimiter, StatsService statsService) {
        this.pokeProxyLimiter = pokeProxyLimiter;
        this.statsService = statsService;
    }

    @GetMapping("/proxy/**")
    public Mono<ResponseEntity<String>> proxy(ServerHttpRequest request){
        String path = request.getPath().pathWithinApplication().value().replaceFirst("/proxy","");
        String ip = request.getRemoteAddress() != null ? request.getRemoteAddress().getAddress().getHostAddress() : "unknown";

        Supplier<Mono<ResponseEntity<String>>> supplier= ()->
                webClient.get()
                        .uri(path)
                        .exchangeToMono(response-> response.toEntity(String.class))
                        .flatMap(response -> statsService.recordRequest(ip,path,response.getStatusCode().value())
                                .thenReturn(response));

        return Mono.defer(()-> Mono.from(
                RateLimiterOperator.<ResponseEntity<String>>of(pokeProxyLimiter)
                        .apply(supplier.get())
        ).onErrorResume(CallNotPermittedException.class, e-> statsService.recordRequest(ip,path,429)
                .thenReturn(ResponseEntity.status(429).body("Too many requests"))
        ));
    }
}
