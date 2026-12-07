package com.ecommerce_microservices.api_gateway.configuration;

import com.ecommerce_microservices.api_gateway.client.AuthenticationClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;

@Configuration
public class HttpServiceClientConfiguration {

    @Bean
    @LoadBalanced
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    @Bean
    public AuthenticationClient authenticationClient(WebClient.Builder webClientBuilder) {
        WebClient webClient = webClientBuilder
            .baseUrl("lb://IDENTITY-SERVICE")
            .build();

        HttpServiceProxyFactory factory = HttpServiceProxyFactory
            .builderFor(WebClientAdapter.create(webClient))
            .build();

        return factory.createClient(AuthenticationClient.class);
    }

}
