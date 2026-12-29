package com.ecommerce_microservices.media_service.configuration;

import com.ecommerce_microservices.media_service.configuration.properties.CloudflareProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.regions.Region;
import lombok.RequiredArgsConstructor;
import java.net.URI;

@Configuration
@RequiredArgsConstructor
public class CloudflareConfiguration {

    private final CloudflareProperties cloudflareProperties;

    @Bean
    public S3Client s3Client() {
        return S3Client.builder()
            .region(Region.of(cloudflareProperties.getRegion()))
            .endpointOverride(URI.create(cloudflareProperties.getEndpoint()))
            .credentialsProvider(StaticCredentialsProvider.create(
                AwsBasicCredentials.create(
                    cloudflareProperties.getCredentials().getAccessKey(),
                    cloudflareProperties.getCredentials().getSecretKey()
                )
            ))
            .build();
    }

    @Bean
    public S3Presigner s3Presigner() {
        return S3Presigner.builder()
            .region(Region.of(cloudflareProperties.getRegion()))
            .endpointOverride(URI.create(cloudflareProperties.getEndpoint()))
            .credentialsProvider(StaticCredentialsProvider.create(
                AwsBasicCredentials.create(
                    cloudflareProperties.getCredentials().getAccessKey(),
                    cloudflareProperties.getCredentials().getSecretKey()
                )
            ))
            .build();
    }

}
