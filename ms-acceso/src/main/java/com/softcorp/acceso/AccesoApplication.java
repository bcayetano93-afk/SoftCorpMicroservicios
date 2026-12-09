package com.softcorp.acceso;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient       // se registra en Eureka con su nombre (ms-acceso)
@SpringBootApplication
public class AccesoApplication {
    public static void main(String[] args) {
        SpringApplication.run(AccesoApplication.class, args);
    }
}