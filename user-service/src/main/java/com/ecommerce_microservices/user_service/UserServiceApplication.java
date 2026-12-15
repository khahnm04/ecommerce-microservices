package com.ecommerce_microservices.user_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@EnableJpaAuditing
@SpringBootApplication
public class UserServiceApplication {

    static void main(String[] args) {
		SpringApplication.run(UserServiceApplication.class, args);
	}

}
