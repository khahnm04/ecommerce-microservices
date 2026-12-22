package com.ecommerce_microservices.inventory_service.configuration;

import com.ecommerce_microservices.inventory_service.client.UserClient;
import com.ecommerce_microservices.inventory_service.interceptor.HttpClientInterceptor;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.client.RestClient;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Bean;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class HttpClientConfiguration {

    private final HttpClientInterceptor httpClientInterceptor;

    @Bean
    @Primary
    RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    @LoadBalanced
    RestClient.Builder builder() {
        return RestClient.builder();
    }

    @Bean
    UserClient userClient() {
        RestClient restClient = builder()
            .baseUrl("http://USER-SERVICE")
            .requestInterceptor(httpClientInterceptor)
            .build();

        HttpServiceProxyFactory proxyFactory = HttpServiceProxyFactory
            .builderFor(RestClientAdapter.create(restClient))
            .build();

        return proxyFactory.createClient(UserClient.class);
    }

}
