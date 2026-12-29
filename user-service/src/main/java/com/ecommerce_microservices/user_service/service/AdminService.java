package com.ecommerce_microservices.user_service.service;

import com.ecommerce_microservices.user_service.dto.request.AdminSearchRequest;
import com.ecommerce_microservices.user_service.dto.request.CreateAdminRequest;
import com.ecommerce_microservices.user_service.dto.request.UpdateAdminRequest;
import com.ecommerce_microservices.user_service.dto.response.PageResponse;
import com.ecommerce_microservices.user_service.dto.response.AdminDetailResponse;
import com.ecommerce_microservices.user_service.dto.response.AdminPageResponse;
import com.ecommerce_microservices.user_service.dto.response.CreateAdminResponse;
import com.ecommerce_microservices.user_service.dto.response.UpdateAdminResponse;
import com.ecommerce_microservices.user_service.dto.response.UpdateAvatarAdminResponse;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;

public interface AdminService {

    AdminDetailResponse getAdminDetailById(UUID id);

    PageResponse<AdminPageResponse> getAllAdmins(int page, int size, AdminSearchRequest request);

    CreateAdminResponse createAdmin(CreateAdminRequest request);

    UpdateAdminResponse updateAdmin(UUID id, UpdateAdminRequest request);

    UpdateAvatarAdminResponse updateAvatar(UUID accountId, MultipartFile file);

    void restoreAdmin(UUID id);

    void softDeleteAdmin(UUID id);

    void hardDeleteAdmin(UUID id);

}
