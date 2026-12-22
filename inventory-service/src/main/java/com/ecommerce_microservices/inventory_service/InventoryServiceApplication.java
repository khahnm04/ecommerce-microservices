package com.ecommerce_microservices.inventory_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@EnableJpaAuditing
@SpringBootApplication
public class InventoryServiceApplication {

    static void main(String[] args) {
		SpringApplication.run(InventoryServiceApplication.class, args);
	}

}
