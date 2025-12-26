# DTO vs Repository - Explication Détaillée

## 🎯 Qu'est-ce qu'un DTO ?

### **DTO = Data Transfer Object (Objet de Transfert de Données)**

Un DTO est une **classe simple** qui sert uniquement à **transporter des données** entre différentes couches de l'application ou entre services.

### **Caractéristiques d'un DTO :**
- ✅ **Pas de logique métier** - Seulement des getters/setters
- ✅ **Structure simple** - Attributs + constructeurs
- ✅ **Sérializable** - Peut être converti en JSON/XML
- ✅ **Validation** - Annotations de validation (@NotNull, @Email, etc.)
- ✅ **Documentation** - Décrit les données échangées

---

## 📊 Exemple Concret de DTO

### **LoginRequest.java - DTO d'Entrée**
```java
package com.rh.auth_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO pour recevoir les données de connexion depuis le client
 * Utilisé pour transporter username/password de manière sécurisée
 */
@Data  // Génère automatiquement getters/setters/toString
public class LoginRequest {
    
    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit faire entre 3 et 50 caractères")
    private String username;
    
    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Le mot de passe doit faire au moins 6 caractères")
    private String password;
    
    private boolean rememberMe = false;
    
    // PAS DE LOGIQUE MÉTIER - Juste transport de données
}
```

### **JwtResponse.java - DTO de Sortie**
```java
package com.rh.auth_service.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

/**
 * DTO pour renvoyer les informations d'authentification au client
 * Contient le token JWT et les infos utilisateur
 */
@Data
@Builder
public class JwtResponse {
    
    private String token;           // Token JWT d'accès
    private String refreshToken;    // Token de renouvellement
    private String type = "Bearer"; // Type de token
    private Long id;               // ID utilisateur
    private String username;       // Nom d'utilisateur
    private String email;          // Email utilisateur
    private List<String> roles;    // Rôles de l'utilisateur
    private Long expiresIn;        // Durée de validité en secondes
    
    // AUCUNE LOGIQUE - Juste structure de données
}
```

### **UserDTO.java - DTO de Données Métier**
```java
package com.rh.auth_service.dto;

import lombok.Data;
import lombok.Builder;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO pour transporter les informations utilisateur
 * Version "propre" sans données sensibles (pas de mot de passe)
 */
@Data
@Builder
public class UserDTO {
    
    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private Long employeeId;        // Référence vers Employee Service
    private Boolean enabled;
    private List<String> roles;     // Noms des rôles (pas les objets complets)
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
    
    // REMARQUE : PAS de mot de passe pour la sécurité !
    // REMARQUE : Rôles simplifiés (String au lieu d'objets Role complets)
}
```

---

## 🗄️ Qu'est-ce qu'un Repository ?

### **Repository = Interface d'Accès aux Données**

Un Repository est une **interface** qui définit les **méthodes pour accéder aux données** dans la base de données.

### **Caractéristiques d'un Repository :**
- ✅ **Interface JPA** - Hérite de JpaRepository
- ✅ **Requêtes automatiques** - CRUD généré automatiquement
- ✅ **Requêtes personnalisées** - Méthodes avec @Query
- ✅ **Accès base de données** - Interaction directe avec la DB
- ✅ **Gestion des entités** - Travaille avec les entités JPA

---

## 📊 Exemple Concret de Repository

### **UserRepository.java - Interface d'Accès aux Données**
```java
package com.rh.auth_service.repository;

import com.rh.auth_service.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'accès aux données des utilisateurs
 * Définit toutes les méthodes pour interagir avec la table user_accounts
 */
@Repository
public interface UserRepository extends JpaRepository<UserAccount, Long> {
    
    // ========== REQUÊTES AUTOMATIQUES (générées par Spring Data JPA) ==========
    
    /**
     * Recherche un utilisateur par nom d'utilisateur
     * Méthode générée automatiquement par Spring Data JPA
     */
    Optional<UserAccount> findByUsername(String username);
    
    /**
     * Recherche un utilisateur par email
     * Méthode générée automatiquement
     */
    Optional<UserAccount> findByEmail(String email);
    
    /**
     * Vérifie si un nom d'utilisateur existe déjà
     * Méthode générée automatiquement
     */
    boolean existsByUsername(String username);
    
    /**
     * Vérifie si un email existe déjà
     * Méthode générée automatiquement
     */
    boolean existsByEmail(String email);
    
    /**
     * Trouve tous les utilisateurs actifs
     * Méthode générée automatiquement
     */
    List<UserAccount> findByEnabled(Boolean enabled);
    
    // ========== REQUÊTES PERSONNALISÉES (avec @Query) ==========
    
    /**
     * Recherche des utilisateurs par mot-clé dans nom/prénom/email
     * Requête JPQL personnalisée
     */
    @Query("SELECT u FROM UserAccount u WHERE " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<UserAccount> searchByKeyword(@Param("keyword") String keyword);
    
    /**
     * Trouve les utilisateurs connectés dans une période
     * Requête JPQL avec paramètres de date
     */
    @Query("SELECT u FROM UserAccount u WHERE u.lastLogin BETWEEN :startDate AND :endDate")
    List<UserAccount> findByLastLoginBetween(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    /**
     * Compte les utilisateurs par statut
     * Requête d'agrégation
     */
    @Query("SELECT COUNT(u) FROM UserAccount u WHERE u.enabled = :enabled")
    Long countByEnabled(@Param("enabled") Boolean enabled);
    
    /**
     * Trouve les utilisateurs ayant un rôle spécifique
     * Requête avec jointure sur la table des rôles
     */
    @Query("SELECT u FROM UserAccount u JOIN u.roles r WHERE r.name = :roleName")
    List<UserAccount> findByRoleName(@Param("roleName") String roleName);
    
    /**
     * Requête SQL native pour des cas complexes
     * Utilise SQL pur au lieu de JPQL
     */
    @Query(value = "SELECT * FROM user_accounts u " +
                   "WHERE u.created_at > :date " +
                   "AND u.enabled = true " +
                   "ORDER BY u.last_login DESC", 
           nativeQuery = true)
    List<UserAccount> findRecentActiveUsers(@Param("date") LocalDateTime date);
}
```

---

## ⚖️ Différences Principales entre DTO et Repository

| **Aspect** | **DTO (Data Transfer Object)** | **Repository** |
|------------|-------------------------------|----------------|
| **Rôle** | Transport de données | Accès aux données |
| **Type** | Classe simple (POJO) | Interface JPA |
| **Contenu** | Attributs + getters/setters | Méthodes de requête |
| **Logique** | Aucune logique métier | Requêtes base de données |
| **Utilisation** | Entre couches/services | Couche d'accès aux données |
| **Sérialisation** | JSON/XML (API REST) | Pas de sérialisation |
| **Validation** | Annotations de validation | Pas de validation |
| **Sécurité** | Filtre les données sensibles | Accès complet aux données |

---

## 🔄 Flux Complet : DTO ↔ Entity ↔ Repository

### **Exemple : Création d'un Utilisateur**

#### **1. Client envoie un DTO**
```java
// Le client envoie ce JSON
{
    "username": "john.doe",
    "email": "john@company.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
}

// Qui est désérialisé en RegisterRequest DTO
RegisterRequest request = new RegisterRequest();
request.setUsername("john.doe");
request.setEmail("john@company.com");
// etc...
```

#### **2. Service convertit DTO → Entity**
```java
@Service
public class UserService {
    
    public UserDTO createUser(RegisterRequest request) {
        // 1. Conversion DTO → Entity
        UserAccount entity = UserAccount.builder()
            .username(request.getUsername())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword())) // Chiffrement
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .enabled(true)
            .build();
        
        // 2. Sauvegarde via Repository
        UserAccount savedEntity = userRepository.save(entity);
        
        // 3. Conversion Entity → DTO pour la réponse
        return UserDTO.builder()
            .id(savedEntity.getId())
            .username(savedEntity.getUsername())
            .email(savedEntity.getEmail())
            .firstName(savedEntity.getFirstName())
            .lastName(savedEntity.getLastName())
            .enabled(savedEntity.getEnabled())
            .createdAt(savedEntity.getCreatedAt())
            // REMARQUE : Pas de mot de passe dans la réponse !
            .build();
    }
}
```

#### **3. Repository sauvegarde l'Entity**
```java
// Le Repository génère automatiquement cette requête SQL :
INSERT INTO user_accounts (username, email, password, first_name, last_name, enabled, created_at)
VALUES ('john.doe', 'john@company.com', '$2a$10$...', 'John', 'Doe', true, '2024-01-15 10:30:00');
```

#### **4. Réponse en DTO**
```java
// Le service retourne ce DTO au client
{
    "id": 1,
    "username": "john.doe",
    "email": "john@company.com",
    "firstName": "John",
    "lastName": "Doe",
    "enabled": true,
    "createdAt": "2024-01-15T10:30:00"
    // PAS de mot de passe pour la sécurité !
}
```

---

## 🎯 Pourquoi Utiliser des DTOs ?

### **1. Sécurité**
```java
// ❌ MAUVAIS : Renvoyer l'entité directement
@GetMapping("/users/{id}")
public UserAccount getUser(@PathVariable Long id) {
    return userRepository.findById(id); // EXPOSE LE MOT DE PASSE !
}

// ✅ BON : Utiliser un DTO
@GetMapping("/users/{id}")
public UserDTO getUser(@PathVariable Long id) {
    UserAccount entity = userRepository.findById(id);
    return convertToDTO(entity); // Filtre les données sensibles
}
```

### **2. Stabilité de l'API**
```java
// Si on change l'entité UserAccount (ajout d'un champ interne)
// L'API reste stable car le DTO ne change pas
public class UserAccount {
    private String internalSystemField; // Nouveau champ interne
    // L'API n'est pas impactée car le DTO reste identique
}
```

### **3. Performance**
```java
// DTO peut contenir seulement les champs nécessaires
public class UserSummaryDTO {
    private Long id;
    private String username;
    // Pas besoin de tous les champs pour une liste
}
```

### **4. Validation Spécifique**
```java
public class CreateUserRequest {
    @NotBlank
    @Size(min = 3, max = 50)
    private String username; // Validation pour création
}

public class UpdateUserRequest {
    @Size(max = 50)
    private String username; // Validation différente pour mise à jour
}
```

---

## 🎯 Pourquoi Utiliser des Repositories ?

### **1. Abstraction de la Base de Données**
```java
// Le service ne connaît pas SQL, seulement les méthodes métier
public class UserService {
    public UserDTO findUserByEmail(String email) {
        // Pas besoin de connaître SQL
        UserAccount user = userRepository.findByEmail(email);
        return convertToDTO(user);
    }
}
```

### **2. Requêtes Automatiques**
```java
// Spring génère automatiquement ces requêtes :
userRepository.findByUsername("john");     // SELECT * FROM users WHERE username = 'john'
userRepository.existsByEmail("john@...");  // SELECT COUNT(*) FROM users WHERE email = '...'
userRepository.deleteById(1L);             // DELETE FROM users WHERE id = 1
```

### **3. Requêtes Personnalisées**
```java
// Pour des cas complexes, on écrit des requêtes JPQL
@Query("SELECT u FROM UserAccount u WHERE u.enabled = true AND u.lastLogin > :date")
List<UserAccount> findActiveUsersSince(@Param("date") LocalDateTime date);
```

### **4. Gestion des Transactions**
```java
// Repository gère automatiquement les transactions
@Transactional
public void updateUser(Long id, String newEmail) {
    UserAccount user = userRepository.findById(id);
    user.setEmail(newEmail);
    userRepository.save(user); // Transaction automatique
}
```

---

## 📋 Résumé Simple

### **DTO = Transporteur de Données**
- 📦 **Rôle** : Transporter des données entre client et serveur
- 🛡️ **Sécurité** : Filtre les informations sensibles
- ✅ **Validation** : Contrôle les données d'entrée
- 📄 **Format** : Structure simple pour JSON/XML

### **Repository = Accès aux Données**
- 🗄️ **Rôle** : Communiquer avec la base de données
- 🔍 **Requêtes** : Méthodes pour chercher, sauvegarder, supprimer
- ⚡ **Performance** : Optimisation des requêtes SQL
- 🔄 **Transactions** : Gestion automatique des transactions

### **Ils Travaillent Ensemble**
```
Client (JSON) → DTO → Service → Repository → Database
                ↓       ↓         ↓
            Validation Logic   SQL Queries
```

**En résumé :** Les DTOs transportent les données de manière sécurisée, les Repositories accèdent aux données de manière efficace. Ils ont des rôles complémentaires dans l'architecture !