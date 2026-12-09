package com.softcorp.incidencias;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients          // busca las interfaces @FeignClient y les crea su implementación
@EnableDiscoveryClient       // se registra en Eureka como ms-incidencias
@SpringBootApplication
public class IncidenciasApplication {
    public static void main(String[] args) {
        SpringApplication.run(IncidenciasApplication.class, args);
    }
}