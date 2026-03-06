package com.unifor.br.gateway.health;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class ReplicaSelector {

    private final RestTemplate restTemplate = new RestTemplate();

    private final Map<String, String> replicas = new LinkedHashMap<>();

    public ReplicaSelector() {
        replicas.put("replica1", "http://localhost:8081");
        replicas.put("replica2", "http://localhost:8082");
    }

    public String getBestReplica() {
        String bestUrl = "";
        long bestLatency = Long.MAX_VALUE;

        for (Map.Entry<String, String> entry : replicas.entrySet()) {
            String url = entry.getValue();
            long latency = measureLatency(url);

            if (latency < bestLatency) {
                bestLatency = latency;
                bestUrl = url;
            }
        }

        System.out.println("Melhor replica: " + bestUrl);
        return bestUrl;
    }

    private long measureLatency(String baseUrl) {
        try {
            long start = System.currentTimeMillis();
            restTemplate.getForObject(baseUrl + "/replica/users", String.class);
            return System.currentTimeMillis() - start;
        } catch (Exception e) {
            System.out.println("Replica indisponível: " + baseUrl);
            return Long.MAX_VALUE;
        }
    }
}