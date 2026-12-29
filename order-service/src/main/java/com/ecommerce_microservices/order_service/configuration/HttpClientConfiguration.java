package com.ecommerce_microservices.order_service.configuration;

import com.ecommerce_microservices.order_service.client.UserClient;
import com.ecommerce_microservices.order_service.client.InventoryClient;
import com.ecommerce_microservices.order_service.client.ProductClient;
import com.ecommerce_microservices.order_service.interceptor.HttpClientInterceptor;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.client.RestClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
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
    public RestClient.Builder restClientBuilder() {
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

    @Bean
    InventoryClient inventoryClient() {
        RestClient restClient = builder()
            .baseUrl("http://INVENTORY-SERVICE")
            .requestInterceptor(httpClientInterceptor)
            .build();

        HttpServiceProxyFactory proxyFactory = HttpServiceProxyFactory
            .builderFor(RestClientAdapter.create(restClient))
            .build();

        return proxyFactory.createClient(InventoryClient.class);
    }

    @Bean
    ProductClient productClient() {
        RestClient restClient = builder()
            .baseUrl("http://PRODUCT-SERVICE")
            .requestInterceptor(httpClientInterceptor)
            .build();

        HttpServiceProxyFactory proxyFactory = HttpServiceProxyFactory
            .builderFor(RestClientAdapter.create(restClient))
            .build();

        return proxyFactory.createClient(ProductClient.class);
    }

}
