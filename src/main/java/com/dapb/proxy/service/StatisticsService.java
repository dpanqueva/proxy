package com.dapb.proxy.service;

import java.util.Map;

public interface StatisticsService {

    public void registerRequest(String ip, String path);

    Map<String, Long> getStatisticsByIp(String ip);
}
