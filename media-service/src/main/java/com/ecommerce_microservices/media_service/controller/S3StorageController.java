package com.ecommerce_microservices.media_service.controller;

import com.ecommerce_microservices.media_service.dto.response.ApiResponse;
import com.ecommerce_microservices.media_service.dto.response.FileResponse;
import com.ecommerce_microservices.media_service.dto.response.PreSignedResponse;
import com.ecommerce_microservices.media_service.service.StorageService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import java.io.IOException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/s3")
public class S3StorageController {

    private final StorageService storageService;

    @PostMapping("/upload")
    ApiResponse<FileResponse> uploadFile(
        @RequestParam("file") MultipartFile file
    ) throws IOException {
        var data = storageService.uploadFile(file);
        return ApiResponse.<FileResponse>builder()
            .code(HttpStatus.CREATED.value())
            .message("File uploaded successfully")
            .data(data)
            .build();
    }

    @GetMapping("/presigned-url")
    ApiResponse<PreSignedResponse> generatePresignedUrl(
        @RequestParam("filename") String filename
    ) {
        var data = storageService.generatePresignedUrl(filename);
        return ApiResponse.<PreSignedResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Presigned URL generated successfully")
            .data(data)
            .build();
    }

}
