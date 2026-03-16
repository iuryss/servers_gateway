package com.unifor.br.server_replica.controller;

import com.unifor.br.server_replica.model.User;
import com.unifor.br.server_replica.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping
public class ReplicaController {

    private final UserService service;

    public ReplicaController(UserService service) {
        this.service = service;
    }

    @PostMapping("/save")
    public User create(@RequestBody User user) throws IOException {
        return service.saveFromClient(user);
    }

    @PostMapping("/replicate")
    public User replicate(@RequestBody User user) throws IOException {
        return service.replicate(user);
    }

    @PostMapping("/sync")
    public void sync(@RequestBody List<User> users) throws IOException {
        service.overwriteAll(users);
    }

    @GetMapping("/data")
    public List<User> list() throws IOException {
        return service.findAll();
    }

    @GetMapping("/health")
    public String health() {
        return "OK:" + service.getRole();
    }

    @PostMapping("/role/primary")
    public void becomePrimary() {
        service.setRole("PRIMARY");
    }

    @PostMapping("/role/replica")
    public void becomeReplica() {
        service.setRole("REPLICA");
    }
}
