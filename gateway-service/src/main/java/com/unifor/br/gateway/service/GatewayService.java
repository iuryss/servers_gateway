package com.unifor.br.gateway.service;

import com.unifor.br.gateway.model.User;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class GatewayService {

    private static class Node {
        private final String name;
        private final String baseUrl;
        private final int priority;

        private Node(String name, String baseUrl, int priority) {
            this.name = name;
            this.baseUrl = baseUrl;
            this.priority = priority;
        }
    }

    private final RestTemplate restTemplate;
    private final List<Node> nodes = new ArrayList<>();
    private final Node originalPrimary;
    private volatile Node currentPrimary;

    public GatewayService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(500);
        factory.setReadTimeout(500);
        this.restTemplate = new RestTemplate(factory);

        Node primary = new Node("primary", "http://localhost:8080", 0);
        Node replica1 = new Node("replica1", "http://localhost:8081", 1);
        Node replica2 = new Node("replica2", "http://localhost:8082", 2);

        nodes.add(primary);
        nodes.add(replica1);
        nodes.add(replica2);
        this.originalPrimary = primary;
        this.currentPrimary = primary;
    }

    public User forwardSave(User user) {
        Node primary = ensurePrimary();
        if (primary == null) {
            return null;
        }
        return restTemplate.postForObject(primary.baseUrl + "/save", user, User.class);
    }

    public String health() {
        Node primary = ensurePrimary();
        if (primary == null) {
            return "NO_PRIMARY";
        }
        return "PRIMARY=" + primary.name;
    }

    @Scheduled(fixedDelay = 1000)
    public void periodicSync() {
        ensurePrimary();
        syncAllReturningNodes();
    }

    private Node ensurePrimary() {
        Node primary = currentPrimary;
        if (primary == null || !isHealthy(primary)) {
            primary = electPrimary();
            currentPrimary = primary;
        } else {
            String health = getHealth(primary);
            if (health != null && !health.contains("PRIMARY")) {
                promote(primary);
            }
        }

        if (primary != null) {
            syncAllReturningNodes();
            demoteOthers(primary);
        }

        return primary;
    }

    private Node electPrimary() {
        for (Node node : nodes) {
            if (isHealthy(node)) {
                promote(node);
                return node;
            }
        }
        return null;
    }

    private void syncAllReturningNodes() {
        Node activePrimary = currentPrimary;
        if (activePrimary == null) {
            return;
        }
        User[] data;
        try {
            data = restTemplate.getForObject(activePrimary.baseUrl + "/data", User[].class);
        } catch (Exception ex) {
            return;
        }

        for (Node node : nodes) {
            if (node == activePrimary) {
                continue;
            }
            if (!isHealthy(node)) {
                continue;
            }
            try {
                restTemplate.postForObject(node.baseUrl + "/sync", data, Void.class);
                demote(node);
            } catch (Exception ignored) {
            }
        }
    }

    private void demoteOthers(Node activePrimary) {
        for (Node node : nodes) {
            if (node != activePrimary) {
                demote(node);
            }
        }
    }

    private void promote(Node node) {
        try {
            restTemplate.postForObject(node.baseUrl + "/role/primary", null, Void.class);
        } catch (Exception ignored) {
        }
    }

    private void demote(Node node) {
        try {
            restTemplate.postForObject(node.baseUrl + "/role/replica", null, Void.class);
        } catch (Exception ignored) {
        }
    }

    private String getHealth(Node node) {
        try {
            return restTemplate.getForObject(node.baseUrl + "/health", String.class);
        } catch (Exception ex) {
            return null;
        }
    }

    private boolean isHealthy(Node node) {
        return getHealth(node) != null;
    }
}
