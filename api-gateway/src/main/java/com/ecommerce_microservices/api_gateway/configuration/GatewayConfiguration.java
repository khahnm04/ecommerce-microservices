package com.ecommerce_microservices.api_gateway.configuration;

import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;

@Configuration
public class GatewayConfiguration {

    @Bean
    public RouteLocator routeLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("user-service", predicateSpec -> predicateSpec
                .path("/api/v1/auth/**", "/api/v1/permissions/**", "/api/v1/roles/**", "/api/v1/admins/**", "/api/v1/customers/**")
                .uri("lb://USER-SERVICE")
            )
            .route("product-service", predicateSpec -> predicateSpec
                .path("/api/v1/categories/**", "/api/v1/attributes/**", "/api/v1/products/**")
                .uri("lb://PRODUCT-SERVICE")
            )
            .route("search-service", predicateSpec -> predicateSpec
                .path("/api/v1/search/**")
                .uri("lb://SEARCH-SERVICE")
            )
            .route("media-service", predicateSpec -> predicateSpec
                .path("/api/v1/s3/**")
                .uri("lb://MEDIA-SERVICE")
            )
            .route("notification-service", predicateSpec -> predicateSpec
                .path("/api/v1/notifications/**")
                .uri("lb://NOTIFICATION-SERVICE")
            )
            .route("order-service", predicateSpec -> predicateSpec
                .path("/api/v1/orders/**")
                .uri("lb://ORDER-SERVICE")
            )
            .build();
    }

}
