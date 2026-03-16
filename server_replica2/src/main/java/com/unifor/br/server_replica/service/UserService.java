package com.unifor.br.server_replica.service;

import com.unifor.br.server_replica.model.User;
import com.unifor.br.server_replica.repository.UserRepositoryReplica;
import org.springframework.stereotype.Service;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Service
public class UserService {

    private final UserRepositoryReplica repository;
    private final RestTemplate restTemplate;

    private final String REPLICA_URL_PRIMARY = "http://localhost:8080/replicate";
    private final String REPLICA_URL_1 = "http://localhost:8081/replicate";
    private volatile String role = "REPLICA";

    public UserService(UserRepositoryReplica repository) {
        this.repository = repository;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(500);
        factory.setReadTimeout(500);
        this.restTemplate = new RestTemplate(factory);
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public User saveFromClient(User user) throws IOException {
        if (!"PRIMARY".equals(role)) {
            return null;
        }
        repository.save(user);
        replicateToReplicas(user);
        return user;
    }

    public User replicate(User user) throws IOException {
        repository.save(user);
        return user;
    }

    public List<User> findAll() throws IOException {
        return repository.findAll();
    }

    public void overwriteAll(List<User> users) throws IOException {
        repository.overwriteAll(users == null ? Collections.emptyList() : users);
    }

    private void replicateToReplicas(User user) {
        try {
            restTemplate.postForObject(REPLICA_URL_PRIMARY, user, User.class);
        } catch (Exception ignored) {
        }
        try {
            restTemplate.postForObject(REPLICA_URL_1, user, User.class);
        } catch (Exception ignored) {
        }
    }
}
