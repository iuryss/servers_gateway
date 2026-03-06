package com.unifor.br.server_principal.service;

import com.unifor.br.server_principal.model.User;
import com.unifor.br.server_principal.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.List;

@Service
public class UserService {

    private final UserRepository repository;
    private final RestTemplate restTemplate = new RestTemplate();

    private final String REPLICA_URL = "http://localhost:8081/replica/users";
    private final String REPLICA_URL2 = "http://localhost:8082/replica/users";

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public User save(User user) throws IOException {
        repository.save(user);

        // Envia para replica
        restTemplate.postForObject(REPLICA_URL, user, User.class);
        restTemplate.postForObject(REPLICA_URL2, user, User.class);
        return user;
    }

    public List<User> findAll() throws IOException {
        return repository.findAll();
    }
}
