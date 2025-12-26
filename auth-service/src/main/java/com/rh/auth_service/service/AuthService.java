package com.rh.auth_service.service;

import com.rh.auth_service.dto.*;
import com.rh.auth_service.model.Role;
import com.rh.auth_service.model.UserAccount;
import com.rh.auth_service.repository.RoleRepository;
import com.rh.auth_service.repository.UserRepository;
import com.rh.auth_service.security.JwtUtils;
import com.rh.auth_service.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtUtils jwtUtils;

    private final com.rh.auth_service.client.EmployeeClient employeeClient;

    @Transactional
    public JwtResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        // Update last login
        userRepository.findByUsername(userDetails.getUsername()).ifPresent(user -> {
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
        });

        log.info("User {} logged in successfully", userDetails.getUsername());

        return JwtResponse.builder()
                .token(jwt)
                .type("Bearer")
                .id(userDetails.getId())
                .username(userDetails.getUsername())
                .email(userDetails.getEmail())
                .roles(roles)
                .employeeId(userDetails.getEmployeeId())
                .build();
    }

    @Transactional
    public MessageResponse register(RegisterRequest registerRequest) {
        // Validate username
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new RuntimeException("Error: Username is already taken!");
        }

        // Validate email
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        // Validate employeeId if provided
        if (registerRequest.getEmployeeId() != null) {
            validateEmployeeExists(registerRequest.getEmployeeId());
        }

        // Create new user account
        UserAccount user = UserAccount.builder()
                .username(registerRequest.getUsername())
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .employeeId(registerRequest.getEmployeeId())
                .enabled(true)
                .build();

        // Set roles
        Set<String> strRoles = registerRequest.getRoles();
        Set<Role> roles = new HashSet<>();

        if (strRoles == null || strRoles.isEmpty()) {
            // Default role: EMPLOYEE
            Role employeeRole = roleRepository.findByName(Role.RoleName.ROLE_EMPLOYEE)
                    .orElseThrow(() -> new RuntimeException("Error: Role EMPLOYEE is not found."));
            roles.add(employeeRole);
        } else {
            strRoles.forEach(role -> {
                switch (role.toUpperCase()) {
                    case "RH":
                    case "ROLE_RH":
                        Role rhRole = roleRepository.findByName(Role.RoleName.ROLE_RH)
                                .orElseThrow(() -> new RuntimeException("Error: Role RH is not found."));
                        roles.add(rhRole);
                        break;
                    default:
                        Role employeeRole = roleRepository.findByName(Role.RoleName.ROLE_EMPLOYEE)
                                .orElseThrow(() -> new RuntimeException("Error: Role EMPLOYEE is not found."));
                        roles.add(employeeRole);
                }
            });
        }

        user.setRoles(roles);
        UserAccount savedUser = userRepository.save(user);

        log.info("User {} registered successfully with roles: {}", user.getUsername(), roles);

        return new MessageResponse("User registered successfully!");
    }

    public UserProfileDTO getProfile(String username) {
        UserAccount user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toList());

        return UserProfileDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .employeeId(user.getEmployeeId())
                .roles(roles)
                .enabled(user.getEnabled())
                .createdAt(user.getCreatedAt())
                .lastLogin(user.getLastLogin())
                .build();
    }

    @Transactional
    public MessageResponse changePassword(String username, ChangePasswordRequest request) {
        UserAccount user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Le mot de passe actuel est incorrect");
        }

        // Update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        log.info("Password changed successfully for user: {}", username);

        return new MessageResponse("Mot de passe modifié avec succès");
    }

    @Transactional
    public UserProfileDTO updateProfile(String username, UpdateProfileRequest request) {
        UserAccount user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            if (!user.getEmail().equals(request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("Error: Email is already in use!");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }

        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }

        user.setUpdatedAt(LocalDateTime.now());
        UserAccount updatedUser = userRepository.save(user);

        List<String> roles = updatedUser.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toList());

        return UserProfileDTO.builder()
                .id(updatedUser.getId())
                .username(updatedUser.getUsername())
                .email(updatedUser.getEmail())
                .firstName(updatedUser.getFirstName())
                .lastName(updatedUser.getLastName())
                .employeeId(updatedUser.getEmployeeId())
                .roles(roles)
                .enabled(updatedUser.getEnabled())
                .createdAt(updatedUser.getCreatedAt())
                .lastLogin(updatedUser.getLastLogin())
                .build();
    }

    private void validateEmployeeExists(Long employeeId) {
        try {
            log.info("Validating employee ID: {}", employeeId);
            com.rh.auth_service.dto.EmployeeDTO employee = employeeClient.getEmployeeById(employeeId);

            if (employee == null) {
                log.error("Employee {} not found (null response)", employeeId);
                throw new RuntimeException("L'employé avec l'ID " + employeeId + " n'existe pas");
            }

            log.info("Employee {} validated successfully: {} {}",
                    employeeId, employee.getPrenom(), employee.getNom());

        } catch (feign.FeignException.NotFound e) {
            log.error("Employee {} not found (404)", employeeId);
            throw new RuntimeException("L'employé avec l'ID " + employeeId + " n'existe pas");
        } catch (feign.FeignException e) {
            log.error("Feign error validating employee {}: {} - {}",
                    employeeId, e.status(), e.getMessage());
            throw new RuntimeException("Erreur lors de la validation de l'employé. Code: " + e.status());
        } catch (RuntimeException e) {
            // Re-throw our custom exceptions
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error validating employee {}: {}", employeeId, e.getMessage(), e);
            throw new RuntimeException(
                    "Impossible de valider l'employé. Le service employé est peut-être indisponible.");
        }
    }
}
