package com.ecommerce_microservices.media_service.configuration.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "cloudflare")
public class CloudflareProperties {

    private Credentials credentials;
    private String region;
    private String publicUrl;
    private String endpoint;
    private String bucket;

    @Getter
    @Setter
    public static class Credentials {
        private String accessKey;
        private String secretKey;
    }

}
