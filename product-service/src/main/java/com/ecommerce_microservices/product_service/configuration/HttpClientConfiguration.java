package com.ecommerce_microservices.product_service.configuration;

import com.ecommerce_microservices.product_service.client.UserClient;
import com.ecommerce_microservices.product_service.interceptor.HttpClientInterceptor;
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
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    @LoadBalanced
    public RestClient.Builder builder() {
        return RestClient.builder();
    }

    @Bean
    public UserClient mediaClient(@LoadBalanced RestClient.Builder builder) {
        RestClient restClient = builder
            .baseUrl("http://USER-SERVICE")
            .requestInterceptor(httpClientInterceptor)
            .build();

        HttpServiceProxyFactory factory = HttpServiceProxyFactory
            .builderFor(RestClientAdapter.create(restClient))
            .build();

        return factory.createClient(UserClient.class);
    }

}
