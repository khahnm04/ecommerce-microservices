package com.ecommerce_microservices.user_service.service.impl;

import com.ecommerce_microservices.user_service.exception.ErrorCode;
import com.ecommerce_microservices.user_service.exception.UserServiceException;
import com.ecommerce_microservices.user_service.enums.AccountStatus;
import com.ecommerce_microservices.user_service.enums.GenderType;
import com.ecommerce_microservices.user_service.entity.Account;
import com.ecommerce_microservices.user_service.entity.Role;
import com.ecommerce_microservices.user_service.entity.Admin;
import com.ecommerce_microservices.user_service.dto.request.AdminSearchRequest;
import com.ecommerce_microservices.user_service.dto.request.CreateAdminRequest;
import com.ecommerce_microservices.user_service.dto.request.UpdateAdminRequest;
import com.ecommerce_microservices.user_service.dto.response.PageResponse;
import com.ecommerce_microservices.user_service.dto.response.AdminDetailResponse;
import com.ecommerce_microservices.user_service.dto.response.AdminPageResponse;
import com.ecommerce_microservices.user_service.dto.response.CreateAdminResponse;
import com.ecommerce_microservices.user_service.dto.response.UpdateAdminResponse;
import com.ecommerce_microservices.user_service.mapper.AccountMapper;
import com.ecommerce_microservices.user_service.mapper.AdminMapper;
import com.ecommerce_microservices.user_service.mapper.RoleMapper;
import com.ecommerce_microservices.user_service.service.AdminService;
import com.ecommerce_microservices.user_service.repository.AdminRepository;
import com.ecommerce_microservices.user_service.repository.AccountRepository;
import com.ecommerce_microservices.user_service.repository.RoleRepository;
import com.ecommerce_microservices.user_service.repository.specification.AdminSpecification;
import com.ecommerce_microservices.user_service.util.PageResponseUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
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
import java.util.stream.Collectors;

import static com.ecommerce_microservices.user_service.constant.PermissionConstant.ADMIN_VIEW;
import static com.ecommerce_microservices.user_service.constant.PermissionConstant.ADMIN_CREATE;
import static com.ecommerce_microservices.user_service.constant.PermissionConstant.ADMIN_UPDATE;
import static com.ecommerce_microservices.user_service.constant.PermissionConstant.ADMIN_TRASH;
import static com.ecommerce_microservices.user_service.constant.PermissionConstant.ADMIN_DELETE;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "ADMIN-SERVICE")
public class AdminServiceImpl implements AdminService {

    private final PasswordEncoder passwordEncoder;
    private final AccountMapper accountMapper;
    private final RoleMapper roleMapper;
    private final AdminMapper adminMapper;
    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final AdminRepository adminRepository;

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + ADMIN_VIEW + "')")
    public AdminDetailResponse getAdminDetailById(UUID id) {
        Admin admin = getAdminById(id);
        return adminMapper.toAdminDetailResponse(admin).toBuilder()
            .accountId(admin.getAccount().getId())
            .email(admin.getAccount().getEmail())
            .phoneNumber(admin.getAccount().getPhoneNumber())
            .status(admin.getAccount().getStatus())
            .roles(admin.getAccount().getRoles().stream()
                .map(role -> AdminDetailResponse.RoleItem.builder()
                    .id(role.getId())
                    .code(role.getCode())
                    .name(role.getName())
                    .description(role.getDescription())
                    .build())
                .collect(Collectors.toSet()))
            .build();
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + ADMIN_VIEW + "')")
    public PageResponse<AdminPageResponse> getAllAdmins(int page, int size, AdminSearchRequest request) {
        page = PageResponseUtil.normalizePage(page);
        size = PageResponseUtil.normalizeSize(size);
        Sort sort = Sort.by(Admin::getCreatedAt).descending();

        Pageable pageable = PageRequest.of(page - 1, size, sort);

        Specification<Admin> specification = Specification.allOf(
            AdminSpecification.hasKeyword(request.keyword()),
            AdminSpecification.isDeleted(request.isDeleted()),
            AdminSpecification.dateBetween(request.startDate(), request.endDate()),
            AdminSpecification.hasStatus(request.status())
        );

        Page<Admin> adminPage = adminRepository.findAll(specification, pageable);
        List<AdminPageResponse> adminPageResponse = adminPage.getContent()
            .stream()
            .map(admin -> {
                Account account = admin.getAccount();
                return adminMapper.toAdminPageResponse(admin).toBuilder()
                    .accountId(account.getId())
                    .email(account.getEmail())
                    .phoneNumber(account.getPhoneNumber())
                    .status(account.getStatus())
                    .build();
            })
            .toList();

        return PageResponse.fromPage(adminPage, adminPageResponse);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + ADMIN_CREATE + "')")
    public CreateAdminResponse createAdmin(CreateAdminRequest request) {
        Account account = accountMapper.toAccount(request);
        account.setPassword(passwordEncoder.encode(request.password()));
        account.setStatus(request.status() == null ? AccountStatus.ACTIVE : request.status());

        List<Role> roles = roleRepository.findAllById(request.roles());
        roles.forEach(account::addRole);

        Admin admin = adminMapper.toAdmin(request);
        admin.setAccount(account);
        admin.setGender(request.gender() == null ? GenderType.OTHER : request.gender());

        try {
            account = accountRepository.saveAndFlush(account);
            admin = adminRepository.save(admin);
        } catch (DataIntegrityViolationException exception) {
            log.warn("Admin creation failed, duplicate entry: email={}", account.getEmail());
            throw new UserServiceException(ErrorCode.ACCOUNT_ALREADY_EXISTS);
        }

        return accountMapper.toCreateAdminResponse(account).toBuilder()
            .accountId(account.getId())
            .fullName(admin.getFullName())
            .dateOfBirth(admin.getDateOfBirth())
            .avatar(admin.getAvatar())
            .gender(admin.getGender())
            .roles(roles.stream()
                .map(Role::getCode)
                .collect(Collectors.toSet()))
            .build();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + ADMIN_UPDATE + "')")
    public UpdateAdminResponse updateAdmin(UUID id, UpdateAdminRequest request) {
        Admin admin = getAdminById(id);
        adminMapper.updateAdmin(admin, request);

        Account account = admin.getAccount();
        accountMapper.updateAccount(admin.getAccount(), request);

        try {
            accountRepository.saveAndFlush(account);
        } catch (DataIntegrityViolationException exception) {
            log.warn("Admin update failed, duplicate entry: id={}", admin.getId());
            throw new UserServiceException(ErrorCode.ADMIN_ALREADY_EXISTS);
        }

        List<Role> roles = roleRepository.findAllById(request.roles());
        account.getRoles().retainAll(roles);
        account.getRoles().addAll(roles);

        return accountMapper.toUpdateAdminResponse(account).toBuilder()
            .accountId(account.getId())
            .fullName(admin.getFullName())
            .dateOfBirth(admin.getDateOfBirth())
            .avatar(admin.getAvatar())
            .gender(admin.getGender())
            .roles(roles.stream()
                .map(Role::getCode)
                .collect(Collectors.toSet()))
            .build();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + ADMIN_TRASH + "')")
    public void restoreAdmin(UUID id) {
        Admin admin = getSoftDeletedAdminById(id);
        admin.setDeletedAt(null);
        admin.getAccount().setDeletedAt(null);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + ADMIN_TRASH + "')")
    public void softDeleteAdmin(UUID id) {
        Admin admin = getAdminById(id);
        admin.setDeletedAt(Instant.now());
        admin.getAccount().setDeletedAt(Instant.now());
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + ADMIN_DELETE + "')")
    public void hardDeleteAdmin(UUID id) {
        Admin admin = getSoftDeletedAdminById(id);
        adminRepository.delete(admin);
        accountRepository.delete(admin.getAccount());
    }

    private Admin getAdminById(UUID id) {
        return adminRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new UserServiceException(ErrorCode.ADMIN_NOT_FOUND));
    }

    private Admin getSoftDeletedAdminById(UUID id) {
        return adminRepository.findByIdAndDeletedAtIsNotNull(id)
            .orElseThrow(() -> new UserServiceException(ErrorCode.ADMIN_NOT_FOUND));
    }

}
