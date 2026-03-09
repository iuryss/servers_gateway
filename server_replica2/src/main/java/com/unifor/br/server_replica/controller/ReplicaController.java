package com.unifor.br.server_replica.controller;

import com.unifor.br.server_replica.model.User;
import com.unifor.br.server_replica.repository.UserRepositoryReplica;
import com.unifor.br.server_replica.service.UserService;
import lombok.Getter;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/replica/users")
public class ReplicaController {

    private final UserRepositoryReplica repository;
    private final UserService service;

    public ReplicaController(UserRepositoryReplica repository, UserService service) {
        this.repository = repository;
        this.service = service;
    }

    @PostMapping
    public User replicate(@RequestBody User user) throws IOException {
        repository.save(user);
        return user;
    }

    @PostMapping("/asprincipal")
    public User asPrincipal(@RequestBody User user) throws IOException {
        service.save(user);
        return user;
    }

    @GetMapping
    public List<User> list() throws IOException {
        return service.findAll();
    }
}