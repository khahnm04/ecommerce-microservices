package com.ecommerce_microservices.media_service.service;

import com.ecommerce_microservices.media_service.dto.response.FileResponse;
import com.ecommerce_microservices.media_service.dto.response.PreSignedResponse;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

public interface StorageService {

    FileResponse uploadFile(MultipartFile file) throws IOException;

    void deleteFile(String fileKey);

    PreSignedResponse generatePresignedUrl(String fileName);

}
