package com.ecommerce_microservices.identity_service.service.impl;

import com.ecommerce_microservices.event.UserCreatedEvent;
import com.ecommerce_microservices.identity_service.client.MediaClient;
import com.ecommerce_microservices.identity_service.entity.Account;
import com.ecommerce_microservices.identity_service.exception.ErrorCode;
import com.ecommerce_microservices.identity_service.exception.UserServiceException;
import com.ecommerce_microservices.identity_service.enums.RoleType;
import com.ecommerce_microservices.identity_service.entity.Role;
import com.ecommerce_microservices.identity_service.dto.request.CreateUserRequest;
import com.ecommerce_microservices.identity_service.dto.response.CreateUserResponse;
import com.ecommerce_microservices.identity_service.dto.response.UserDetailResponse;
import com.ecommerce_microservices.identity_service.dto.response.FileResponse;
import com.ecommerce_microservices.identity_service.mapper.UserMapper;
import com.ecommerce_microservices.identity_service.service.RoleService;
import com.ecommerce_microservices.identity_service.service.UserService;
import com.ecommerce_microservices.identity_service.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "USER-SERVICE")
public class UserServiceImpl implements UserService {

    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final RoleService roleService;
    private final UserRepository userRepository;
    private final MediaClient mediaClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public CreateUserResponse createUser(CreateUserRequest request) {
        Account user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(request.password()));

        Role role = roleService.createRole(RoleType.CUSTOMER.name());
        user.addRole(role);

        try {
            userRepository.save(user);

            UserCreatedEvent userCreatedEvent = new UserCreatedEvent(user.getId(), user.getEmail());
            kafkaTemplate.send("user-created", user.getId(), userCreatedEvent);
            log.info("Published UserCreatedEvent to Kafka topic 'user-created' for userId: {}", user.getId());
        } catch (DataIntegrityViolationException exception) {
            log.error("Account already exists");
            throw new UserServiceException(ErrorCode.USER_ALREADY_EXISTS);
        }
        return userMapper.toCreateUserResponse(user);
    }

    @Override
    public UserDetailResponse myInfo(String userId) {
        Account user = userRepository.findById(userId)
            .orElseThrow(() -> new UserServiceException(ErrorCode.USER_NOT_FOUND));

        return userMapper.toUserDetailResponse(user);
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public List<UserDetailResponse> getAllUsers() {
        return userRepository.findAll()
            .stream()
            .map(userMapper::toUserDetailResponse)
            .toList();
    }

    @Override
    public String updateAvatar(String userId, MultipartFile file) {
        Account user = userRepository.findById(userId)
            .orElseThrow(() -> new UserServiceException(ErrorCode.USER_NOT_FOUND));

        try {
            FileResponse response = mediaClient.uploadFile(file).data();
            String avatarUrl = response.url();

            user.setAvatarUrl(avatarUrl);
            userRepository.save(user);

            return avatarUrl;
        } catch (Exception e) {
            log.error("Failed to upload file", e);
            throw new UserServiceException(ErrorCode.MEDIA_UPLOAD_FAILED);
        }
    }

}
