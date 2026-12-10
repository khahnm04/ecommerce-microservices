package com.ecommerce_microservices.identity_service.service.impl;

import com.ecommerce_microservices.identity_service.entity.Permission;
import com.ecommerce_microservices.identity_service.dto.response.PermissionResponse;
import com.ecommerce_microservices.identity_service.mapper.PermissionMapper;
import com.ecommerce_microservices.identity_service.repository.PermissionRepository;
import com.ecommerce_microservices.identity_service.service.PermissionService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionMapper permissionMapper;
    private final PermissionRepository permissionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponse> getAllPermissions() {
        List<Permission> permissions = permissionRepository.findAll();
        return permissions.stream()
            .map(permissionMapper::toPermissionResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getPermissionCodes(UUID accountId, boolean isAdmin) {
        if (isAdmin) {
            return permissionRepository.findAllCodes();
        }
        return permissionRepository.findCodesByAccountId(accountId);
    }

}
