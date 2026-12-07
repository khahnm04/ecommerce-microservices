package com.ecommerce_microservices.identity_service.service;

import com.ecommerce_microservices.identity_service.dto.request.CreateUserRequest;
import com.ecommerce_microservices.identity_service.dto.response.CreateUserResponse;
import com.ecommerce_microservices.identity_service.dto.response.UserDetailResponse;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface UserService {

    CreateUserResponse createUser(CreateUserRequest request);

    UserDetailResponse myInfo(String userId);

    List<UserDetailResponse> getAllUsers();

    String updateAvatar(String userId, MultipartFile file);

}
