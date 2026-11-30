package com.ecommerce_microservices.media_service.service.impl;

import com.ecommerce_microservices.media_service.dto.response.FileResponse;
import com.ecommerce_microservices.media_service.service.StorageService;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.io.IOException;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "S3-STORAGE")
public class S3StorageService implements StorageService {

    @Override
    public FileResponse uploadFile(MultipartFile file) throws IOException {
        return null;
    }

    @Override
    public void deleteFile(String fileKey) {
    }

    @Override
    public String generatePresignedUrl(String fileKey) {
        return "";
    }

}
