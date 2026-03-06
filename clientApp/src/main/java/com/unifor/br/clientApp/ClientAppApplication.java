package com.unifor.br.clientApp;

import com.unifor.br.clientApp.model.User;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class ClientAppApplication {

    public static void main(String[] args) {

        SpringApplication.run(ClientAppApplication.class, args);

        String url = "http://localhost:8085/users";

        RestTemplate restTemplate = new RestTemplate();

        User usuario = new User(1L, "cuida", "email@email.com");

        restTemplate.postForObject(url,usuario, String.class);

        System.out.println("usuario enviado com sucesso");
    }

}
