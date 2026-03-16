package com.unifor.br.gateway.controller;

import com.unifor.br.gateway.model.User;
import com.unifor.br.gateway.service.GatewayService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class GatewayController {

    private final GatewayService service;

    public GatewayController(GatewayService service) {
        this.service = service;
    }

    @PostMapping("/save")
    public User save(@RequestBody User user) {
        return service.forwardSave(user);
    }

    @GetMapping("/health")
    public String health() {
        return service.health();
    }
}
