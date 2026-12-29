package com.ecommerce_microservices.media_service.service.impl;

import com.ecommerce_microservices.media_service.configuration.properties.CloudflareProperties;
import com.ecommerce_microservices.media_service.dto.response.FileResponse;
import com.ecommerce_microservices.media_service.dto.response.PreSignedResponse;
import com.ecommerce_microservices.media_service.service.StorageService;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.core.sync.RequestBody;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.io.IOException;
import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "R2-STORAGE")
public class R2StorageService implements StorageService {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final CloudflareProperties cloudflareProperties;

    @Override
    public PreSignedResponse generatePresignedUrl(String fileName) {
        String key = generateKey(fileName);

        PutObjectRequest objectRequest = PutObjectRequest.builder()
            .bucket(cloudflareProperties.getBucket())
            .key(key)
            .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
            .signatureDuration(Duration.ofMinutes(10))
            .putObjectRequest(objectRequest)
            .build();

        PresignedPutObjectRequest presignedRequest = s3Presigner.presignPutObject(presignRequest);
        String url = presignedRequest.url().toExternalForm();

        return PreSignedResponse.builder()
            .url(url)
            .key(key)
            .build();
    }

    @Override
    public FileResponse uploadFile(MultipartFile file) throws IOException {
        String originalFilename = Objects.requireNonNull(file.getOriginalFilename());
        String key = generateKey(originalFilename);

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
            .bucket(cloudflareProperties.getBucket())
            .key(key)
            .contentType(file.getContentType())
            .build();

        RequestBody requestBody = RequestBody.fromInputStream(file.getInputStream(), file.getSize());
        s3Client.putObject(putObjectRequest, requestBody);

        String url = cloudflareProperties.getPublicUrl() + "/" + key;

        return FileResponse.builder()
            .key(key)
            .fileName(file.getOriginalFilename())
            .contentType(file.getContentType())
            .size(file.getSize())
            .url(url)
            .build();
    }

    @Override
    public void deleteFile(String fileKey) {
        DeleteObjectRequest request = DeleteObjectRequest.builder()
            .bucket(cloudflareProperties.getBucket())
            .key(fileKey)
            .build();

        s3Client.deleteObject(request);
        log.info("Deleted file: {}", fileKey);
    }

    private String generateKey(String originalFilename) {
        String uuid = UUID.randomUUID().toString();
        return (originalFilename != null) ? uuid + "-" + originalFilename : uuid;
    }

}
