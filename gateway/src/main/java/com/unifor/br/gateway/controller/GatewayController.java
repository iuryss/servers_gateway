package com.unifor.br.gateway.controller;

import com.unifor.br.gateway.health.HealthChecker;
import com.unifor.br.gateway.health.ReplicaSelector;
import com.unifor.br.gateway.model.User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RestController
@RequestMapping("/users")
public class GatewayController {

    private final HealthChecker healthChecker;
    private final ReplicaSelector replicaSelector;
    private final RestTemplate restTemplate = new RestTemplate();

    private final String PRINCIPAL_URL = "http://localhost:8080/users";

    public GatewayController(HealthChecker healthChecker, ReplicaSelector replicaSelector) {
        this.healthChecker = healthChecker;
        this.replicaSelector = replicaSelector;
    }

    @PostMapping
    public User create(@RequestBody User user) {
        if (healthChecker.isPrincipalOnline()) {
            System.out.println("➡️ Enviando para o PRINCIPAL");
            return restTemplate.postForObject(PRINCIPAL_URL, user, User.class);
        } else {
            String bestReplica = replicaSelector.getBestReplica();
            String replicaUrl = bestReplica + "/replica/users";
            System.out.println("➡️ Principal fora! Enviando para replica: " + replicaUrl);
            return restTemplate.postForObject(replicaUrl, user, User.class);
        }
    }

    @GetMapping
    public List list() {
        if (healthChecker.isPrincipalOnline()) {
            System.out.println("➡️ Buscando do PRINCIPAL");
            return restTemplate.getForObject(PRINCIPAL_URL, List.class);
        } else {
            String bestReplica = replicaSelector.getBestReplica();
            String replicaUrl = bestReplica + "/replica/users";
            System.out.println("➡️ Principal fora! Buscando do replica: " + replicaUrl);
            return restTemplate.getForObject(replicaUrl, List.class);
        }
    }
}