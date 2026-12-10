package com.ecommerce_microservices.user_service.service.impl;

import com.ecommerce_microservices.user_service.entity.Admin;
import com.ecommerce_microservices.user_service.dto.request.CreateAdminRequest;
import com.ecommerce_microservices.user_service.dto.response.CreateAdminResponse;
import com.ecommerce_microservices.user_service.mapper.AdminMapper;
import com.ecommerce_microservices.user_service.service.AdminService;
import com.ecommerce_microservices.user_service.repository.AdminRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "ADMIN-SERVICE")
public class AdminServiceImpl implements AdminService {

    private final AdminMapper adminMapper;
    private final AdminRepository adminRepository;

    @Override
    @Transactional
    public CreateAdminResponse createAdmin(CreateAdminRequest request) {
        Admin admin = adminMapper.toAdmin(request);
        admin = adminRepository.save(admin);
        log.info("Admin created success, email={}", admin.getEmail());
        return adminMapper.toCreateAdminResponse(admin);
    }

}
