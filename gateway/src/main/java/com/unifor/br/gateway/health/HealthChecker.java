package com.unifor.br.gateway.health;

import com.unifor.br.gateway.sync.SyncService;
import lombok.Getter;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@Getter
public class HealthChecker {

    private final RestTemplate restTemplate = new RestTemplate();
    private final SyncService syncService;

    private boolean principalOnline = true;

    private final String PRINCIPAL_HEALTH = "http://localhost:8080/users";
    private final String REPLICA1_HEALTH  = "http://localhost:8081/replica/users";
    private final String REPLICA2_HEALTH  = "http://localhost:8082/replica/users";

    public HealthChecker(SyncService syncService) {
        this.syncService = syncService;
    }

    @Scheduled(fixedDelay = 5000)
    public void checkPrincipal() {
        try {
            restTemplate.getForObject(PRINCIPAL_HEALTH, String.class);
            if (!principalOnline) {
                System.out.println("✅ Principal voltou ao ar!");
                syncService.syncPrincipal();
            }
            principalOnline = true;
        } catch (Exception e) {
            if (principalOnline) {
                System.out.println("❌ Principal caiu! Gateway assumindo controle.");
            }
            principalOnline = false;
        }
    }

}