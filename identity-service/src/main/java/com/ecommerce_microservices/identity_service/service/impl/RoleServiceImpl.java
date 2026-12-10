package com.ecommerce_microservices.identity_service.service.impl;

import com.ecommerce_microservices.identity_service.dto.request.UpdateRoleRequest;
import com.ecommerce_microservices.identity_service.dto.response.*;
import com.ecommerce_microservices.identity_service.exception.ErrorCode;
import com.ecommerce_microservices.identity_service.exception.IdentityServiceException;
import com.ecommerce_microservices.identity_service.entity.Role;
import com.ecommerce_microservices.identity_service.entity.Permission;
import com.ecommerce_microservices.identity_service.dto.request.RoleSearchRequest;
import com.ecommerce_microservices.identity_service.dto.request.CreateRoleRequest;
import com.ecommerce_microservices.identity_service.mapper.RoleMapper;
import com.ecommerce_microservices.identity_service.mapper.PermissionMapper;
import com.ecommerce_microservices.identity_service.service.RoleService;
import com.ecommerce_microservices.identity_service.repository.RoleRepository;
import com.ecommerce_microservices.identity_service.repository.PermissionRepository;
import com.ecommerce_microservices.identity_service.repository.specification.RoleSpecification;
import com.ecommerce_microservices.identity_service.util.PageResponseUtil;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "ROLE-SERVICE")
public class RoleServiceImpl implements RoleService {

    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Override
    @Transactional(readOnly = true)
    public RoleDetailResponse getRoleDetailById(UUID id) {
        Role role = getRoleById(id);
        return roleMapper.toRoleDetailResponse(role).toBuilder()
            .permissions(role.getPermissions().stream()
                .map(permissionMapper::toPermissionResponse)
                .toList())
            .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RolePageResponse> getAllRoles(int page, int size, RoleSearchRequest request) {
        page = PageResponseUtil.normalizePage(page);
        size = PageResponseUtil.normalizeSize(size);
        Sort sort = Sort.by(Role::getCreatedAt).descending();

        Pageable pageable = PageRequest.of(page - 1, size, sort);

        Specification<Role> specification = Specification.allOf(
            RoleSpecification.hasKeyword(request.keyword()),
            RoleSpecification.isDeleted(request.isDeleted()),
            RoleSpecification.dateBetween(request.startDate(), request.endDate())
        );

        Page<Role> rolePage = roleRepository.findAll(specification, pageable);
        List<RolePageResponse> rolePageResponse = rolePage.getContent()
            .stream()
            .map(roleMapper::toRolePageResponse)
            .toList();

        return PageResponse.fromPage(rolePage, rolePageResponse);
    }

    @Override
    @Transactional
    public CreateRoleResponse createRole(CreateRoleRequest request) {
        Role role = roleMapper.toRole(request);
        List<Permission> permissions = permissionRepository.findAllById(request.permissions());
        permissions.forEach(role::addPermission);
        try {
            role = roleRepository.save(role);
        } catch (DataIntegrityViolationException exception) {
            log.warn("Role creation failed, duplicate entry: code={}", role.getCode());
            throw new IdentityServiceException(ErrorCode.ROLE_ALREADY_EXISTS);
        }
        return roleMapper.toCreateRoleResponse(role).toBuilder()
            .permissions(permissions.stream()
                .map(Permission::getCode)
                .toList())
            .build();
    }

    @Override
    @Transactional
    public UpdateRoleResponse updateRole(UUID id, UpdateRoleRequest request) {
        Role role = getRoleById(id);
        roleMapper.updateRole(role, request);
        List<Permission> permissions = permissionRepository.findAllById(request.permissions());

        role.getPermissions().retainAll(permissions);
        role.getPermissions().addAll(permissions);

        return roleMapper.toUpdateRoleResponse(role).toBuilder()
            .permissions(permissions.stream()
                .map(Permission::getCode)
                .toList())
            .build();
    }

    @Override
    @Transactional
    public void restoreRole(UUID id) {
        Role role = getSoftDeletedRoleById(id);
        role.setDeletedAt(null);
    }

    @Override
    @Transactional
    public void softDeleteRole(UUID id) {
        Role role = getRoleById(id);
        role.setDeletedAt(Instant.now());
    }

    @Override
    @Transactional
    public void hardDeleteRole(UUID id) {
        Role role = getSoftDeletedRoleById(id);
        roleRepository.delete(role);
    }

    private Role getRoleById(UUID id) {
        return roleRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new IdentityServiceException(ErrorCode.ROLE_NOT_FOUND));
    }

    private Role getSoftDeletedRoleById(UUID id) {
        return roleRepository.findByIdAndDeletedAtIsNotNull(id)
            .orElseThrow(() -> new IdentityServiceException(ErrorCode.ROLE_NOT_FOUND));
    }

}
