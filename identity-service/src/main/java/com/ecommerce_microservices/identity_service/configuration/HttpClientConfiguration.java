package com.ecommerce_microservices.identity_service.configuration;

import com.ecommerce_microservices.identity_service.client.MediaClient;
import com.ecommerce_microservices.identity_service.client.UserClient;
import com.ecommerce_microservices.identity_service.interceptor.HttpClientInterceptor;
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
    public MediaClient mediaClient() {
        return createClient("http://MEDIA-SERVICE", MediaClient.class);
    }

    @Bean
    public UserClient userClient() {
        return createClient("http://USER-SERVICE", UserClient.class);
    }

    private <T> T createClient(String baseUrl, Class<T> clientType) {
        RestClient restClient = builder()
            .baseUrl(baseUrl)
            .requestInterceptor(httpClientInterceptor)
            .build();

        return HttpServiceProxyFactory
            .builderFor(RestClientAdapter.create(restClient))
            .build()
            .createClient(clientType);
    }

}
