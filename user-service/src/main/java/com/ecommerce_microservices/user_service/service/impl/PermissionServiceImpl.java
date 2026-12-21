package com.ecommerce_microservices.user_service.service.impl;

import com.ecommerce_microservices.user_service.entity.Permission;
import com.ecommerce_microservices.user_service.dto.response.PermissionResponse;
import com.ecommerce_microservices.user_service.mapper.PermissionMapper;
import com.ecommerce_microservices.user_service.repository.PermissionRepository;
import com.ecommerce_microservices.user_service.service.PermissionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionMapper permissionMapper;
    private final PermissionRepository permissionRepository;

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<PermissionResponse> getAllPermissions() {
        List<Permission> permissions = permissionRepository.findAll();
        return permissions.stream()
            .map(permissionMapper::toPermissionResponse)
            .toList();
    }

}
