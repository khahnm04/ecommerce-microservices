package com.ecommerce_microservices.product_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@EnableJpaAuditing
@SpringBootApplication
public class ProductServiceApplication {

    static void main(String[] args) {
		SpringApplication.run(ProductServiceApplication.class, args);
	}

}
