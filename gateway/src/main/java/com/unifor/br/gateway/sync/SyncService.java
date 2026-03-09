package com.unifor.br.gateway.sync;

import com.unifor.br.gateway.health.ReplicaSelector;
import com.unifor.br.gateway.model.User;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
public class SyncService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ReplicaSelector replicaSelector;

    private final String PRINCIPAL_URL = "http://localhost:8080/users";
    private final String PRINCIPAL_URL_SYNC = "http://localhost:8080/users/sync";

    public SyncService(ReplicaSelector replicaSelector) {
        this.replicaSelector = replicaSelector;
    }

    public void syncPrincipal() {
        try {
            System.out.println("Iniciando sincronização do principal");

            String bestReplica = replicaSelector.getBestReplica();
            String replicaUrl = bestReplica + "/replica/users";
            User[] replicaUsers = restTemplate.getForObject(replicaUrl, User[].class);

            User[] principalUsers = restTemplate.getForObject(PRINCIPAL_URL, User[].class);

            if (replicaUsers == null) {
                System.out.println("Nenhum dado encontrado no replica.");
                return;
            }

            List<User> principalList = principalUsers != null
                    ? Arrays.asList(principalUsers)
                    : List.of();

            int count = 0;
            for (User user : replicaUsers) {
                boolean jaExiste = principalList.stream()
                        .anyMatch(u -> u.getId().equals(user.getId()));

                if (!jaExiste) {
                    restTemplate.postForObject(PRINCIPAL_URL_SYNC, user, User.class);
                    count++;
                }
            }

            System.out.println("Sincronização concluída! " + count + " usuário(s) enviado(s) ao principal.");

        } catch (Exception e) {
            System.out.println("Erro na sincronização: " + e.getMessage());
        }
    }
}