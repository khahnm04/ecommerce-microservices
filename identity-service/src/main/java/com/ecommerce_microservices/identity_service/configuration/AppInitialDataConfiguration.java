package com.ecommerce_microservices.identity_service.configuration;

import com.ecommerce_microservices.identity_service.entity.Account;
import com.ecommerce_microservices.identity_service.enums.RoleType;
import com.ecommerce_microservices.identity_service.entity.Role;
import com.ecommerce_microservices.identity_service.repository.RoleRepository;
import com.ecommerce_microservices.identity_service.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.jspecify.annotations.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "USER-INIT-DATA")
public class AppInitialDataConfiguration implements CommandLineRunner {

    private static final String ADMIN_EMAIL = "admin@javabuilder.com";
    private static final String ADMIN_PASSWORD = "12345678";

    private static final String SELLER_EMAIL = "seller@javabuilder.com";
    private static final String SELLER_PASSWORD = "12345678";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String @NonNull ... args) {
        if(!userRepository.existsByEmail(ADMIN_EMAIL)) {
            Role adminRole = roleRepository.findByName(RoleType.ADMIN.name())
                .orElseGet(() -> roleRepository.save(Role.builder()
                    .name(RoleType.ADMIN.name())
                    .description("Admin role")
                    .build()));

            Account user = Account.builder()
                .email(ADMIN_EMAIL)
                .password(passwordEncoder.encode(ADMIN_PASSWORD))
                .build();

            user.addRole(adminRole);
            userRepository.save(user);
        }

        if(!userRepository.existsByEmail(SELLER_EMAIL)) {
            Role adminRole = roleRepository.findByName(RoleType.SELLER.name())
                .orElseGet(() -> roleRepository.save(Role.builder()
                    .name(RoleType.SELLER.name())
                    .description("Seller role")
                    .build()));

            Account user = Account.builder()
                .email(SELLER_EMAIL)
                .password(passwordEncoder.encode(SELLER_PASSWORD))
                .build();

            user.addRole(adminRole);
            userRepository.save(user);
        }

        log.info("Initial data created successfully");
    }
    
}
