package com.ecommerce_microservices.user_service.service.impl;

import com.ecommerce_microservices.event.AccountCreatedEvent;
import com.ecommerce_microservices.user_service.messaging.producer.AccountEventProducer;
import com.ecommerce_microservices.user_service.exception.ErrorCode;
import com.ecommerce_microservices.user_service.exception.UserServiceException;
import com.ecommerce_microservices.user_service.enums.RoleType;
import com.ecommerce_microservices.user_service.enums.AccountStatus;
import com.ecommerce_microservices.user_service.enums.GenderType;
import com.ecommerce_microservices.user_service.entity.Customer;
import com.ecommerce_microservices.user_service.entity.Account;
import com.ecommerce_microservices.user_service.entity.Role;
import com.ecommerce_microservices.user_service.dto.request.CustomerSearchRequest;
import com.ecommerce_microservices.user_service.dto.request.CreateCustomerRequest;
import com.ecommerce_microservices.user_service.dto.request.UpdateCustomerRequest;
import com.ecommerce_microservices.user_service.dto.response.PageResponse;
import com.ecommerce_microservices.user_service.dto.response.CustomerDetailResponse;
import com.ecommerce_microservices.user_service.dto.response.CustomerPageResponse;
import com.ecommerce_microservices.user_service.dto.response.CreateCustomerResponse;
import com.ecommerce_microservices.user_service.dto.response.UpdateCustomerResponse;
import com.ecommerce_microservices.user_service.mapper.CustomerMapper;
import com.ecommerce_microservices.user_service.service.CustomerService;
import com.ecommerce_microservices.user_service.repository.AccountRepository;
import com.ecommerce_microservices.user_service.repository.RoleRepository;
import com.ecommerce_microservices.user_service.repository.CustomerRepository;
import com.ecommerce_microservices.user_service.repository.specification.CustomerSpecification;
import com.ecommerce_microservices.user_service.util.PageResponseUtils;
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

import static com.ecommerce_microservices.user_service.constant.PermissionConstant.CUSTOMER_VIEW;
import static com.ecommerce_microservices.user_service.constant.PermissionConstant.CUSTOMER_UPDATE;
import static com.ecommerce_microservices.user_service.constant.PermissionConstant.CUSTOMER_TRASH;
import static com.ecommerce_microservices.user_service.constant.PermissionConstant.CUSTOMER_DELETE;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "CUSTOMER-SERVICE")
public class CustomerServiceImpl implements CustomerService {

    private final PasswordEncoder passwordEncoder;
    private final CustomerMapper customerMapper;
    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final CustomerRepository customerRepository;
    private final AccountEventProducer accountEventProducer;

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + CUSTOMER_VIEW + "')")
    public CustomerDetailResponse getCustomerDetailById(UUID id) {
        Customer customer = getCustomerById(id);
        return customerMapper.toCustomerDetailResponse(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDetailResponse getCustomerDetailByAccountId(UUID accountId) {
        Customer customer = getCustomerByAccountId(accountId);
        return customerMapper.toCustomerDetailResponse(customer);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + CUSTOMER_VIEW + "')")
    public PageResponse<CustomerPageResponse> getAllCustomers(int page, int size, CustomerSearchRequest request) {
        page = PageResponseUtils.normalizePage(page);
        size = PageResponseUtils.normalizeSize(size);
        Sort sort = Sort.by(Customer::getCreatedAt).descending();

        Pageable pageable = PageRequest.of(page - 1, size, sort);

        Specification<Customer> specification = Specification.allOf(
            CustomerSpecification.hasKeyword(request.keyword()),
            CustomerSpecification.isDeleted(request.isDeleted()),
            CustomerSpecification.dateBetween(request.startDate(), request.endDate()),
            CustomerSpecification.hasStatus(request.status())
        );

        Page<Customer> customerPage = customerRepository.findAll(specification, pageable);
        List<CustomerPageResponse> customerPageResponse = customerPage.getContent()
            .stream()
            .map(customerMapper::toCustomerPageResponse)
            .toList();

        return PageResponse.fromPage(customerPage, customerPageResponse);
    }

    @Override
    @Transactional
    public CreateCustomerResponse createCustomer(CreateCustomerRequest request) {
        Account account = customerMapper.toAccount(request);
        account.setPassword(passwordEncoder.encode(request.password()));
        account.setStatus(request.status() == null ? AccountStatus.ACTIVE : request.status());

        Role role = roleRepository.findByCodeAndDeletedAtIsNull(RoleType.CUSTOMER.name())
            .orElseThrow(() -> new UserServiceException(ErrorCode.ROLE_NOT_FOUND));
        account.addRole(role);

        Customer customer = customerMapper.toCustomer(request);
        customer.setAccount(account);
        customer.setGender(request.gender() == null ? GenderType.OTHER : request.gender());

        try {
            account = accountRepository.saveAndFlush(account);
            customer = customerRepository.save(customer);
        } catch (DataIntegrityViolationException exception) {
            log.warn("Customer creation failed, duplicate entry: email={}", account.getEmail());
            throw new UserServiceException(ErrorCode.ACCOUNT_ALREADY_EXISTS);
        }

        AccountCreatedEvent accountCreatedEvent = AccountCreatedEvent.builder()
            .accountId(account.getId())
            .email(account.getEmail())
            .build();

        accountEventProducer.sendAccountCreated(accountCreatedEvent);
        return customerMapper.toCreateCustomerResponse(customer);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + CUSTOMER_UPDATE + "')")
    public UpdateCustomerResponse updateCustomer(UUID id, UpdateCustomerRequest request) {
        Customer customer = getCustomerById(id);
        customerMapper.updateCustomer(customer, request);

        Account account = customer.getAccount();
        customerMapper.updateAccount(account, request);

        try {
            accountRepository.saveAndFlush(account);
        } catch (DataIntegrityViolationException exception) {
            log.warn("Customer update failed, duplicate entry: email={}", account.getEmail());
            throw new UserServiceException(ErrorCode.CUSTOMER_ALREADY_EXISTS);
        }
        return customerMapper.toUpdateCustomerResponse(customer);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + CUSTOMER_TRASH + "')")
    public void restoreCustomer(UUID id) {
        Customer customer = getSoftDeletedCustomerById(id);
        customer.setDeletedAt(null);
        customer.getAccount().setDeletedAt(null);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + CUSTOMER_TRASH + "')")
    public void softDeleteCustomer(UUID id) {
        Customer customer = getCustomerById(id);
        customer.setDeletedAt(Instant.now());
        customer.getAccount().setDeletedAt(Instant.now());
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + CUSTOMER_DELETE + "')")
    public void hardDeleteCustomer(UUID id) {
        Customer customer = getSoftDeletedCustomerById(id);
        customerRepository.delete(customer);
        accountRepository.delete(customer.getAccount());
    }

    private Customer getCustomerById(UUID id) {
        return customerRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new UserServiceException(ErrorCode.CUSTOMER_NOT_FOUND));
    }

    private Customer getSoftDeletedCustomerById(UUID id) {
        return customerRepository.findByIdAndDeletedAtIsNotNull(id)
            .orElseThrow(() -> new UserServiceException(ErrorCode.CUSTOMER_NOT_FOUND));
    }

    private Customer getCustomerByAccountId(UUID accountId) {
        return customerRepository.findByAccountIdAndDeletedAtIsNull(accountId)
            .orElseThrow(() -> new UserServiceException(ErrorCode.CUSTOMER_NOT_FOUND));
    }

}
