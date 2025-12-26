package com.rh.auth_service.controller;

import com.rh.auth_service.dto.UserDTO;
import com.rh.auth_service.dto.UserStatisticsDTO;
import com.rh.auth_service.dto.UpdateUserRequest;
import com.rh.auth_service.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {
    
    private final UserService userService;
    
    @GetMapping
    @PreAuthorize("hasRole('RH')")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        log.info("GET /api/auth/users - Récupération de tous les utilisateurs");
        List<UserDTO> users = userService.getAllUsers();
        log.info("✅ {} utilisateurs récupérés", users.size());
        return ResponseEntity.ok(users);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('RH')")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        log.info("GET /api/auth/users/{} - Récupération de l'utilisateur", id);
        UserDTO user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RH')")
    public ResponseEntity<UserDTO> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        log.info("PUT /api/auth/users/{} - Modification de l'utilisateur", id);
        UserDTO user = userService.updateUser(id, request);
        log.info("✅ Utilisateur {} modifié avec succès", id);
        return ResponseEntity.ok(user);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('RH')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        log.info("DELETE /api/auth/users/{} - Suppression de l'utilisateur", id);
        userService.deleteUser(id);
        log.info("✅ Utilisateur {} supprimé avec succès", id);
        return ResponseEntity.noContent().build();
    }
    
    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('RH')")
    public ResponseEntity<UserDTO> activateUser(@PathVariable Long id) {
        log.info("PUT /api/auth/users/{}/activate - Activation de l'utilisateur", id);
        UserDTO user = userService.activateUser(id);
        log.info("✅ Utilisateur {} activé avec succès", id);
        return ResponseEntity.ok(user);
    }
    
    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('RH')")
    public ResponseEntity<UserDTO> deactivateUser(@PathVariable Long id) {
        log.info("PUT /api/auth/users/{}/deactivate - Désactivation de l'utilisateur", id);
        UserDTO user = userService.deactivateUser(id);
        log.info("✅ Utilisateur {} désactivé avec succès", id);
        return ResponseEntity.ok(user);
    }
    
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('RH')")
    public ResponseEntity<UserStatisticsDTO> getStatistics() {
        log.info("GET /api/auth/users/statistics - Récupération des statistiques");
        UserStatisticsDTO stats = userService.getStatistics();
        log.info("✅ Statistiques: {} total, {} actifs, {} inactifs", 
                stats.getTotalUsers(), stats.getActiveUsers(), stats.getInactiveUsers());
        return ResponseEntity.ok(stats);
    }
}
