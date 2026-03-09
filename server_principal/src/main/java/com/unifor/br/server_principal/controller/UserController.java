package com.unifor.br.server_principal.controller;

import com.unifor.br.server_principal.model.User;
import com.unifor.br.server_principal.repository.UserRepository;
import com.unifor.br.server_principal.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService service;
    private final UserRepository repository;

    public UserController(UserService service, UserRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @PostMapping
    public User create(@RequestBody User user) throws IOException {
        return service.save(user);
    }

    @PostMapping("/sync")
    public User sync(@RequestBody User user) throws IOException {
        repository.save(user);
        return user;

    }

    @GetMapping
    public List<User> list() throws IOException {
        return service.findAll();
    }
}