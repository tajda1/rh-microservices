package com.rh.auth_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * ATTENTION: Cette entité stocke les mots de passe en clair.
 * Ceci est une MAUVAISE PRATIQUE de sécurité et ne devrait être utilisé
 * QUE dans un environnement de développement/démonstration.
 * NE JAMAIS utiliser en production !
 */
@Entity
@Table(name = "plain_passwords")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlainPassword {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private Long userId;
    
    @Column(nullable = false)
    private String password;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @Column
    private LocalDateTime updatedAt;
}
