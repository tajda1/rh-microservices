package com.rh.auth_service.repository;

import com.rh.auth_service.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserAccount, Long> {
    
    Optional<UserAccount> findByUsername(String username);
    
    Optional<UserAccount> findByEmail(String email);
    
    Boolean existsByUsername(String username);
    
    Boolean existsByEmail(String email);
    
    Optional<UserAccount> findByEmployeeId(Long employeeId);
    
    // Méthodes pour les statistiques
    Long countByEnabled(Boolean enabled);
}
