package com.ecommerce_microservices.identity_service.service.impl;

import com.ecommerce_microservices.identity_service.client.UserClient;
import com.ecommerce_microservices.identity_service.entity.Account;
import com.ecommerce_microservices.identity_service.entity.Role;
import com.ecommerce_microservices.identity_service.dto.request.CreateAccountAdminRequest;
import com.ecommerce_microservices.identity_service.dto.request.CreateAdminRequest;
import com.ecommerce_microservices.identity_service.dto.response.CreateAccountAdminResponse;
import com.ecommerce_microservices.identity_service.exception.ErrorCode;
import com.ecommerce_microservices.identity_service.exception.IdentityServiceException;
import com.ecommerce_microservices.identity_service.mapper.AccountMapper;
import com.ecommerce_microservices.identity_service.service.AccountService;
import com.ecommerce_microservices.identity_service.repository.AccountRepository;
import com.ecommerce_microservices.identity_service.repository.RoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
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

@Service
@RequiredArgsConstructor
@Slf4j(topic = "ACCOUNT-SERVICE")
public class AccountServiceImpl implements AccountService {

    private final UserClient userClient;
    private final PasswordEncoder passwordEncoder;
    private final AccountMapper accountMapper;
    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public CreateAccountAdminResponse createAccountAdmin(CreateAccountAdminRequest request) {
        Account account = accountMapper.toAccount(request);
        account.setPassword(passwordEncoder.encode(request.password()));

        List<Role> roles = roleRepository.findAllById(request.roles());
        roles.forEach(account::addRole);

        try {
            account = accountRepository.save(account);
        } catch (DataIntegrityViolationException exception) {
            log.warn("Account creation failed, duplicate entry: email={}", account.getEmail());
            throw new IdentityServiceException(ErrorCode.ACCOUNT_ALREADY_EXISTS);
        }

        CreateAdminRequest createAdminRequest = accountMapper.toCreateAdminRequest(request)
            .toBuilder()
            .accountId(account.getId())
            .build();

        var createAdmin = userClient.createAdmin(createAdminRequest);
        if(createAdmin == null || createAdmin.code() != 201 || createAdmin.data() == null) {
            throw new IdentityServiceException(ErrorCode.EXTERNAL_SERVICE_ERROR);
        }

        return accountMapper.toCreateAccountAdminResponse(account).toBuilder()
            .accountId(account.getId())
            .fullName(request.fullName())
            .dateOfBirth(request.dateOfBirth())
            .avatar(request.avatar())
            .gender(request.gender())
            .roles(roles.stream()
                .map(Role::getCode)
                .collect(Collectors.toSet()))
            .build();
    }

}
