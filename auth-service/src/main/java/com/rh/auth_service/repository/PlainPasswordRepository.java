package com.rh.auth_service.repository;

import com.rh.auth_service.model.PlainPassword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlainPasswordRepository extends JpaRepository<PlainPassword, Long> {
    Optional<PlainPassword> findByUserId(Long userId);
    void deleteByUserId(Long userId);
}
