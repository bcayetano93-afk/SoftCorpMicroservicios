package com.softcorp.soporte;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

// ms-soporte: atención técnica (HU07 repuestos, HU08 informe técnico, HU09 diccionario de fallas)
// y los 2 charts de soporte del dashboard. Base de datos propia: MariaDB (soporte_db).
@EnableFeignClients          // activa IncidenciaClient y AccesoClient
@EnableDiscoveryClient       // se registra en Eureka como ms-soporte
@SpringBootApplication
public class SoporteApplication {
    public static void main(String[] args) {
        SpringApplication.run(SoporteApplication.class, args);
    }
}
