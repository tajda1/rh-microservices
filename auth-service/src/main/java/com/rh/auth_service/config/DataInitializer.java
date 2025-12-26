package com.rh.auth_service.config;

import com.rh.auth_service.model.Role;
import com.rh.auth_service.model.UserAccount;
import com.rh.auth_service.repository.RoleRepository;
import com.rh.auth_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final RoleRepository roleRepository;
    
    private final UserRepository userRepository;
    
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        // Initialize roles
        initializeRoles();
        
        // Create default admin user if not exists
        createDefaultAdmin();
    }
    
    private void initializeRoles() {
        if (roleRepository.count() == 0) {
            log.info("Initializing roles...");
            
            Role rhRole = Role.builder()
                    .name(Role.RoleName.ROLE_RH)
                    .description("HR role with full access to the system")
                    .build();
            roleRepository.save(rhRole);
            
            Role employeeRole = Role.builder()
                    .name(Role.RoleName.ROLE_EMPLOYEE)
                    .description("Employee role with basic access")
                    .build();
            roleRepository.save(employeeRole);
            
            log.info("Roles initialized successfully");
        }
    }
    
    private void createDefaultAdmin() {
        if (!userRepository.existsByUsername("rhadmin")) {
            log.info("Creating default RH user...");
            
            Role rhRole = roleRepository.findByName(Role.RoleName.ROLE_RH)
                    .orElseThrow(() -> new RuntimeException("RH role not found"));
            
            UserAccount rhUser = UserAccount.builder()
                    .username("rhadmin")
                    .email("rh@company.com")
                    .password(passwordEncoder.encode("rh123"))
                    .firstName("RH")
                    .lastName("Admin")
                    .roles(Set.of(rhRole))
                    .enabled(true)
                    .build();
            
            userRepository.save(rhUser);
            log.info("Default RH user created: username=rhadmin, password=rh123");
        }
    }
}
