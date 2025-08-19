package com.dapb.proxy.controller;

import com.dapb.proxy.service.StatisticsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.net.URISyntaxException;

@RestController
@RequestMapping("/api/v1/proxy")
public class ProxyController {

    private final StatisticsService statisticsService;
    private final RestTemplate restTemplate;

    public ProxyController(StatisticsService statisticsService, RestTemplate restTemplate) {
        this.statisticsService = statisticsService;
        this.restTemplate = restTemplate;
    }

    @GetMapping("/{path}")
    public ResponseEntity<?> forwardRequest(
            @PathVariable String path,
            HttpServletRequest request,
            HttpServletResponse response) throws URISyntaxException {

        // Registrar estadísticas
        statisticsService.registerRequest(request.getRemoteAddr(), path);

        // Construir URL destino
        URI targetUrl = new URI("https://pokeapi.co/api/v2/pokemon-species/" + path);

        // Forward la solicitud
        RequestEntity<?> requestEntity = RequestEntity
                .get(targetUrl)
                .build();

        return restTemplate.exchange(requestEntity, Object.class);
    }


}
