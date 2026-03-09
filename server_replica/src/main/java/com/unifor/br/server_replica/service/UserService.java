package com.unifor.br.server_replica.service;

import com.unifor.br.server_replica.model.User;
import com.unifor.br.server_replica.repository.UserRepositoryReplica;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.List;

@Service
public class UserService {

    private final UserRepositoryReplica repository;
    private final RestTemplate restTemplate = new RestTemplate();

    private final String REPLICA_URL2 = "http://localhost:8082/replica/users";

    public UserService(UserRepositoryReplica repository) {

        this.repository = repository;
    }

    public User save(User user) throws IOException {
        repository.save(user);

        restTemplate.postForObject(REPLICA_URL2, user, User.class);

        return user;
    }

    public List<User> findAll() throws IOException {
        return repository.findAll();
    }
}

