package com.ecommerce_microservices.user_service.client;

import com.ecommerce_microservices.user_service.dto.response.ApiResponse;
import com.ecommerce_microservices.user_service.dto.response.FileResponse;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

@HttpExchange()
public interface MediaClient {

    @PostExchange("/api/v1/r2/upload")
    ApiResponse<FileResponse> uploadFile(
        @RequestPart MultipartFile file
    );

    @DeleteExchange("/api/v1/r2")
    ApiResponse<FileResponse> deleteFile(
        @RequestParam String fileKey
    );

}
