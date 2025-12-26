package com.rh.auth_service.service;

import com.rh.auth_service.dto.UserDTO;
import com.rh.auth_service.dto.UserStatisticsDTO;
import com.rh.auth_service.dto.UpdateUserRequest;
import com.rh.auth_service.model.Role;
import com.rh.auth_service.model.UserAccount;
import com.rh.auth_service.repository.RoleRepository;
import com.rh.auth_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final com.rh.auth_service.repository.PlainPasswordRepository plainPasswordRepository;
    
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public UserDTO getUserById(Long id) {
        UserAccount user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + id));
        return convertToDTO(user);
    }
    
    @Transactional
    public UserDTO updateUser(Long id, UpdateUserRequest request) {
        UserAccount user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + id));
        
        // Mettre à jour l'email
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            user.setEmail(request.getEmail());
        }
        
        // Mettre à jour le mot de passe si fourni
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            
            // Mettre à jour le mot de passe en clair
            plainPasswordRepository.findByUserId(user.getId()).ifPresentOrElse(
                plainPwd -> {
                    plainPwd.setPassword(request.getPassword());
                    plainPwd.setUpdatedAt(LocalDateTime.now());
                    plainPasswordRepository.save(plainPwd);
                },
                () -> {
                    com.rh.auth_service.model.PlainPassword plainPwd = new com.rh.auth_service.model.PlainPassword();
                    plainPwd.setUserId(user.getId());
                    plainPwd.setPassword(request.getPassword());
                    plainPwd.setCreatedAt(LocalDateTime.now());
                    plainPasswordRepository.save(plainPwd);
                }
            );
        }
        
        // Mettre à jour les rôles
        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            Set<Role> roles = request.getRoles().stream()
                    .map(roleName -> {
                        Role.RoleName roleEnum = Role.RoleName.valueOf(roleName);
                        return roleRepository.findByName(roleEnum)
                                .orElseThrow(() -> new RuntimeException("Rôle non trouvé: " + roleName));
                    })
                    .collect(Collectors.toSet());
            user.setRoles(roles);
        }
        
        // Mettre à jour le statut
        if (request.getActive() != null) {
            user.setEnabled(request.getActive());
        }
        
        user.setUpdatedAt(LocalDateTime.now());
        UserAccount savedUser = userRepository.save(user);
        
        return convertToDTO(savedUser);
    }
    
    @Transactional
    public void deleteUser(Long id) {
        UserAccount user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + id));
        
        // Supprimer le mot de passe en clair
        plainPasswordRepository.deleteByUserId(id);
        
        userRepository.delete(user);
    }
    
    @Transactional
    public UserDTO activateUser(Long id) {
        UserAccount user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + id));
        user.setEnabled(true);
        user.setUpdatedAt(LocalDateTime.now());
        UserAccount savedUser = userRepository.save(user);
        return convertToDTO(savedUser);
    }
    
    @Transactional
    public UserDTO deactivateUser(Long id) {
        UserAccount user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + id));
        user.setEnabled(false);
        user.setUpdatedAt(LocalDateTime.now());
        UserAccount savedUser = userRepository.save(user);
        return convertToDTO(savedUser);
    }
    
    public UserStatisticsDTO getStatistics() {
        long total = userRepository.count();
        long active = userRepository.countByEnabled(true);
        long inactive = userRepository.countByEnabled(false);
        
        return UserStatisticsDTO.builder()
                .totalUsers(total)
                .activeUsers(active)
                .inactiveUsers(inactive)
                .build();
    }
    
    private UserDTO convertToDTO(UserAccount user) {
        List<String> roleNames = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toList());
        
        // Récupérer le mot de passe en clair si disponible
        String plainPassword = plainPasswordRepository.findByUserId(user.getId())
                .map(com.rh.auth_service.model.PlainPassword::getPassword)
                .orElse(null);
        
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .password(plainPassword)
                .roles(roleNames)
                .active(user.getEnabled())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
