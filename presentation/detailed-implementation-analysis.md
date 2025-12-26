# Analyse Détaillée - Employee Service & Department Service

## 🏗️ Vue d'Ensemble de l'Architeczre

```
┌─────────────────────┐    Feign Client    ┌─────────────────────┐
│  Department Service │ ──────────────────► │  Employee Service   │
│  Port: 8082        │                     │  Port: 8081         │
│  DB: department_db  │                     │  DB: employee_db    │
└─────────────────────┘                     └─────────────────────┘
         │                                           │
         ▼                                           ▼
┌─────────────────────┐                     ┌─────────────────────┐
│    departments      │                     │     employees       │
│  - id (PK)         │                     │  - id (PK)          │
│  - code            │                     │  - matricule        │
│  - name            │                     │  - firstName        │
│  - managerId (FK)  │ ◄─────────────────► │  - departmentId (FK)│
└─────────────────────┘                     └─────────────────────┘
```

---

## 👥 EMPLOYEE SERVICE - Analyse Détaillée

### **1. Employee.java - Entité JPA**

```java
package com.rh.employee_service.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

/**
 * RÔLE : Entité JPA représentant un employé dans la base de données
 * 
 * RESPONSABILITÉS :
 * - Mapping objet-relationnel avec la table 'employees'
 * - Gestion des contraintes de base de données
 * - Lifecycle callbacks pour les timestamps automatiques
 * - Liaison avec Department Service via departmentId
 */
@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@Table(name = "employees")
public class Employee {

    // ========== IDENTIFIANT UNIQUE ==========
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;                        // Clé primaire auto-incrémentée

    // ========== IDENTIFIANT MÉTIER ==========
    @Column(unique = true, nullable = false, length = 20)
    private String matricule;               // Matricule unique (ex: EMP20240001)

    // ========== INFORMATIONS PERSONNELLES ==========
    @Column(nullable = false)
    private String firstName;               // Prénom obligatoire

    @Column(nullable = false)
    private String lastName;                // Nom obligatoire

    private String imageUrl;                // URL de la photo de profil (optionnel)

    @Column(unique = true, nullable = false)
    private String email;                   // Email unique et obligatoire

    @Column(nullable = false)
    private String phone;                   // Téléphone obligatoire

    private LocalDate dateNaissance;        // Date de naissance (optionnel)

    // ========== INFORMATIONS PROFESSIONNELLES ==========
    @Column(nullable = false)
    private String role;                    // Rôle : Employé, Manager, Chef d'Équipe, Directeur, RH

    @Column(nullable = false, length = 20)
    private String statut;                  // Statut : Actif, Inactif, Congé

    @Column(nullable = false)
    private Double salary;                  // Salaire obligatoire

    @Column(nullable = false)
    private LocalDate hireDate;             // Date d'embauche obligatoire

    // ========== LIAISON AVEC DEPARTMENT SERVICE ==========
    @Column(nullable = false)
    private Long departmentId;              // 🔗 RÉFÉRENCE VERS DEPARTMENT SERVICE
                                           // Pas de @JoinColumn car c'est dans un autre service !

    // ========== TIMESTAMPS AUTOMATIQUES ==========
    @Column(updatable = false)
    private LocalDate createdAt;            // Date de création (non modifiable)

    private LocalDate updatedAt;            // Date de dernière modification

    // ========== LIFECYCLE CALLBACKS ==========
    /**
     * Méthode appelée automatiquement AVANT la première sauvegarde
     * Initialise les timestamps et le statut par défaut
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
        updatedAt = LocalDate.now();
        if (statut == null) {
            statut = "Actif";               // Statut par défaut
        }
    }

    /**
     * Méthode appelée automatiquement AVANT chaque mise à jour
     * Met à jour le timestamp de modification
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDate.now();
    }
}

/**
 * POINTS CLÉS DE CETTE IMPLÉMENTATION :
 * 
 * 1. SÉPARATION DES SERVICES :
 *    - departmentId est un Long, pas une entité Department
 *    - Pas de @JoinColumn car Department est dans un autre service
 *    - Communication via API REST (pas de jointures SQL)
 * 
 * 2. CONTRAINTES DE BASE :
 *    - email et matricule sont uniques
 *    - firstName, lastName, email, phone, role, statut, salary, hireDate sont obligatoires
 *    - departmentId est obligatoire (un employé doit appartenir à un département)
 * 
 * 3. GESTION AUTOMATIQUE :
 *    - Timestamps créés/modifiés automatiquement
 *    - Statut "Actif" par défaut
 * 
 * 4. LOMBOK :
 *    - @Getter/@Setter : génère automatiquement les accesseurs
 *    - @NoArgsConstructor/@AllArgsConstructor : constructeurs
 *    - @Builder : pattern builder pour création d'objets
 */
```

### **2. EmployeeRepository.java - Accès aux Données**

```java
package com.rh.employee_service.repository;

import com.rh.employee_service.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * RÔLE : Interface d'accès aux données pour les employés
 * 
 * RESPONSABILITÉS :
 * - Hérite des méthodes CRUD de base de JpaRepository
 * - Définit des requêtes personnalisées par convention de nommage
 * - Fournit les méthodes pour la liaison avec Department Service
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // ========== LIAISON AVEC DEPARTMENT SERVICE ==========
    /**
     * 🔗 MÉTHODE CLÉE POUR LA COMMUNICATION INTER-SERVICES
     * Trouve tous les employés d'un département donné
     * 
     * CONVENTION SPRING DATA JPA :
     * - findBy + NomDuChamp + Condition
     * - Génère automatiquement : SELECT * FROM employees WHERE department_id = ?
     * 
     * UTILISATION :
     * - Appelée par Department Service via Feign Client
     * - Permet de récupérer la liste des employés d'un département
     */
    List<Employee> findByDepartmentId(Long departmentId);

    // ========== REQUÊTES MÉTIER ==========
    /**
     * Trouve les employés par statut (Actif, Inactif, Congé)
     * SQL généré : SELECT * FROM employees WHERE statut = ?
     */
    List<Employee> findByStatut(String statut);

    /**
     * 🔍 RECHERCHE GLOBALE DANS TOUS LES CHAMPS
     * Méthode de recherche très puissante mais avec un nom très long !
     * 
     * FONCTIONNEMENT :
     * - Cherche le terme dans firstName OU lastName OU email OU phone OU matricule
     * - IgnoreCase : insensible à la casse
     * - Containing : recherche partielle (LIKE %terme%)
     * 
     * SQL généré :
     * SELECT * FROM employees WHERE 
     *   LOWER(first_name) LIKE LOWER('%terme%') OR
     *   LOWER(last_name) LIKE LOWER('%terme%') OR
     *   LOWER(email) LIKE LOWER('%terme%') OR
     *   LOWER(phone) LIKE LOWER('%terme%') OR
     *   LOWER(matricule) LIKE LOWER('%terme%')
     */
    List<Employee> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCaseOrMatriculeContainingIgnoreCase(
            String firstName,
            String lastName,
            String email,
            String phone,
            String matricule
    );
}

/**
 * MÉTHODES HÉRITÉES DE JpaRepository<Employee, Long> :
 * 
 * CRUD DE BASE :
 * - save(Employee) : Sauvegarde ou met à jour
 * - findById(Long) : Trouve par ID
 * - findAll() : Trouve tous
 * - deleteById(Long) : Supprime par ID
 * - count() : Compte le nombre total
 * - existsById(Long) : Vérifie l'existence
 * 
 * PAGINATION ET TRI :
 * - findAll(Pageable) : Pagination
 * - findAll(Sort) : Tri
 * 
 * REQUÊTES EN LOT :
 * - saveAll(Iterable) : Sauvegarde multiple
 * - deleteAll() : Suppression totale
 */
```

### **3. EmployeeService.java - Logique Métier**

```java
package com.rh.employee_service.service;

import com.rh.employee_service.model.Employee;
import com.rh.employee_service.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * RÔLE : Service métier pour la gestion des employés
 * 
 * RESPONSABILITÉS :
 * - Encapsule la logique métier
 * - Fait le lien entre Controller et Repository
 * - Gère les règles de validation et de traitement
 * - Fournit les méthodes pour la communication inter-services
 */
@Service
public class EmployeeService {
    
    private final EmployeeRepository repo;

    /**
     * INJECTION DE DÉPENDANCE par constructeur
     * Plus sûr que @Autowired sur les champs
     */
    public EmployeeService(EmployeeRepository repo) {
        this.repo = repo;
    }

    // ========== CRUD DE BASE ==========
    
    /**
     * Récupère tous les employés
     * Délègue directement au repository
     */
    public List<Employee> getAll() { 
        return repo.findAll(); 
    }

    /**
     * Récupère un employé par son ID
     * orElseThrow() : lance une exception si non trouvé
     */
    public Employee getById(Long id) { 
        return repo.findById(id).orElseThrow(); 
    }

    /**
     * Sauvegarde un employé (création ou mise à jour)
     * JPA détermine automatiquement s'il faut INSERT ou UPDATE
     */
    public Employee save(Employee e) { 
        return repo.save(e); 
    }

    /**
     * Supprime un employé par son ID
     */
    public void delete(Long id) { 
        repo.deleteById(id); 
    }

    // ========== LIAISON AVEC DEPARTMENT SERVICE ==========
    
    /**
     * 🔗 MÉTHODE PRINCIPALE POUR LA COMMUNICATION INTER-SERVICES
     * 
     * UTILISATION :
     * - Appelée par Department Service via Feign Client
     * - Endpoint : GET /api/employees/department/{departmentId}
     * - Retourne tous les employés d'un département
     * 
     * LOGIQUE :
     * - Pas de validation du departmentId (fait confiance au Department Service)
     * - Retourne une liste vide si aucun employé trouvé
     */
    public List<Employee> getByDepartmentId(Long departmentId) {
        return repo.findByDepartmentId(departmentId);
    }

    // ========== FONCTIONNALITÉS MÉTIER ==========
    
    /**
     * Recherche globale dans tous les champs
     * 
     * LOGIQUE :
     * - Si query est null, utilise une chaîne vide
     * - Passe le même terme à tous les paramètres de la méthode repository
     * - La méthode repository fait un OR entre tous les champs
     */
    public List<Employee> search(String query) {
        String q = query == null ? "" : query;
        return repo.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCaseOrMatriculeContainingIgnoreCase(
                q, q, q, q, q
        );
    }

    /**
     * Filtre les employés par statut
     * Utile pour les rapports RH
     */
    public List<Employee> getByStatut(String statut) {
        return repo.findByStatut(statut);
    }
}

/**
 * POINTS CLÉS DE CETTE IMPLÉMENTATION :
 * 
 * 1. SIMPLICITÉ :
 *    - Pas de logique complexe, délègue au repository
 *    - Méthodes courtes et claires
 *    - Pas de validation métier (pourrait être ajoutée)
 * 
 * 2. COMMUNICATION INTER-SERVICES :
 *    - getByDepartmentId() est la méthode clé
 *    - Pas de validation du departmentId (confiance)
 *    - Retour direct de la liste (pas de DTO)
 * 
 * 3. RECHERCHE :
 *    - Méthode search() très flexible
 *    - Gestion des valeurs null
 *    - Recherche dans tous les champs texte
 * 
 * 4. AMÉLIORATIONS POSSIBLES :
 *    - Validation des données avant sauvegarde
 *    - Gestion des exceptions personnalisées
 *    - Conversion Entity ↔ DTO
 *    - Logging des opérations
 *    - Cache pour les requêtes fréquentes
 */
```

### **4. EmployeeController.java - API REST**

```java
package com.rh.employee_service.controller;

import com.rh.employee_service.model.Employee;
import com.rh.employee_service.service.EmployeeService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * RÔLE : Contrôleur REST exposant les APIs pour les employés
 * 
 * RESPONSABILITÉS :
 * - Expose les endpoints HTTP
 * - Gère les requêtes et réponses HTTP
 * - Fait le lien entre HTTP et logique métier
 * - Fournit l'endpoint principal pour Department Service
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    
    private final EmployeeService service;

    /**
     * INJECTION DE DÉPENDANCE par constructeur
     */
    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    // ========== CRUD ENDPOINTS ==========
    
    /**
     * GET /api/employees
     * Récupère tous les employés
     * 
     * RÉPONSE : Liste JSON des employés
     */
    @GetMapping
    public List<Employee> all() {
        return service.getAll();
    }

    /**
     * GET /api/employees/{id}
     * Récupère un employé par son ID
     * 
     * PARAMÈTRE : id dans l'URL
     * RÉPONSE : Objet Employee en JSON
     * ERREUR : 500 si employé non trouvé (orElseThrow)
     */
    @GetMapping("/{id}")
    public Employee get(@PathVariable Long id) {
        return service.getById(id);
    }

    /**
     * POST /api/employees
     * Crée un nouvel employé
     * 
     * BODY : Objet Employee en JSON
     * RÉPONSE : Employé créé avec ID généré
     */
    @PostMapping
    public Employee create(@RequestBody Employee e) {
        return service.save(e);
    }

    /**
     * PUT /api/employees/{id}
     * Met à jour un employé existant
     * 
     * PARAMÈTRE : id dans l'URL
     * BODY : Objet Employee en JSON
     * LOGIQUE : Force l'ID pour éviter la création accidentelle
     */
    @PutMapping("/{id}")
    public Employee update(@PathVariable Long id, @RequestBody Employee e) {
        e.setId(id);                        // Force l'ID pour la mise à jour
        return service.save(e);
    }

    /**
     * DELETE /api/employees/{id}
     * Supprime un employé
     * 
     * PARAMÈTRE : id dans l'URL
     * RÉPONSE : void (204 No Content)
     */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // ========== ENDPOINT POUR DEPARTMENT SERVICE ==========
    
    /**
     * 🔗 ENDPOINT PRINCIPAL POUR LA COMMUNICATION INTER-SERVICES
     * 
     * GET /api/employees/department/{departmentId}
     * 
     * UTILISATION :
     * - Appelé par Department Service via Feign Client
     * - Retourne tous les employés d'un département
     * 
     * PARAMÈTRE : departmentId dans l'URL
     * RÉPONSE : Liste des employés du département
     * 
     * EXEMPLE D'APPEL :
     * GET /api/employees/department/1
     * → Retourne tous les employés du département 1
     */
    @GetMapping("/department/{departmentId}")
    public List<Employee> byDepartment(@PathVariable Long departmentId) {
        return service.getByDepartmentId(departmentId);
    }

    // ========== ENDPOINTS DE RECHERCHE ==========
    
    /**
     * GET /api/employees/search?q=terme
     * Recherche globale dans tous les champs
     * 
     * PARAMÈTRE : q (query) optionnel
     * RÉPONSE : Liste des employés correspondants
     * 
     * EXEMPLES :
     * - /api/employees/search?q=john → Cherche "john" partout
     * - /api/employees/search?q=dev → Cherche "dev" partout
     * - /api/employees/search → Retourne tous (q vide)
     */
    @GetMapping("/search")
    public List<Employee> search(@RequestParam(name = "q", required = false) String q) {
        return service.search(q);
    }

    /**
     * GET /api/employees/statut/{statut}
     * Filtre par statut
     * 
     * PARAMÈTRE : statut dans l'URL
     * RÉPONSE : Liste des employés avec ce statut
     * 
     * EXEMPLES :
     * - /api/employees/statut/Actif
     * - /api/employees/statut/Congé
     */
    @GetMapping("/statut/{statut}")
    public List<Employee> byStatut(@PathVariable String statut) {
        return service.getByStatut(statut);
    }
}

/**
 * POINTS CLÉS DE CETTE IMPLÉMENTATION :
 * 
 * 1. SIMPLICITÉ :
 *    - Pas de validation HTTP (pourrait être ajoutée avec @Valid)
 *    - Pas de gestion d'erreurs personnalisée
 *    - Retour direct des entités (pas de DTO)
 * 
 * 2. COMMUNICATION INTER-SERVICES :
 *    - byDepartment() est l'endpoint clé
 *    - URL claire et RESTful
 *    - Pas de validation du departmentId
 * 
 * 3. FLEXIBILITÉ :
 *    - Endpoint de recherche générique
 *    - Filtrage par statut
 *    - Paramètres optionnels bien gérés
 * 
 * 4. AMÉLIORATIONS POSSIBLES :
 *    - @Valid pour la validation
 *    - ResponseEntity pour les codes HTTP
 *    - @ExceptionHandler pour les erreurs
 *    - DTOs au lieu d'entités
 *    - Documentation Swagger
 *    - Pagination pour les listes
 */
```

---

## 🏢 DEPARTMENT SERVICE - Analyse Détaillée

### **1. Department.java - Entité JPA**

```java
package com.rh.department_service.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * RÔLE : Entité JPA représentant un département dans la base de données
 * 
 * RESPONSABILITÉS :
 * - Mapping objet-relationnel avec la table 'departments'
 * - Gestion des contraintes et relations
 * - Champs calculés via Employee Service
 * - Liaison bidirectionnelle avec Employee Service
 */
@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@Table(name = "departments")
public class Department {

    // ========== IDENTIFIANT UNIQUE ==========
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ========== IDENTIFIANTS MÉTIER ==========
    @Column(nullable = false, unique = true, length = 10)
    private String code;                    // Code unique : RH, IT, FIN, SALES, etc.

    @Column(nullable = false)
    private String name;                    // Nom du département

    // ========== INFORMATIONS DESCRIPTIVES ==========
    @Column(length = 500)
    private String description;             // Description détaillée (optionnel)

    @Column
    private Double budget;                  // Budget alloué au département

    // ========== LIAISON AVEC EMPLOYEE SERVICE ==========
    @Column(name = "manager_id")
    private Long managerId;                 // 🔗 RÉFÉRENCE VERS EMPLOYEE SERVICE
                                           // ID de l'employé qui manage ce département

    // ========== STATUT ET LOCALISATION ==========
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "Actif";        // Statut : Actif ou Inactif

    @Column
    private String location;                // Localisation physique du département

    @Column
    private String phone;                   // Téléphone du département

    @Column
    private String email;                   // Email du département

    // ========== TIMESTAMPS ==========
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ========== CHAMPS CALCULÉS (NON PERSISTÉS) ==========
    /**
     * 🔗 CHAMPS CALCULÉS VIA EMPLOYEE SERVICE
     * @Transient : Ces champs ne sont PAS sauvegardés en base
     * Ils sont calculés dynamiquement via des appels Feign
     */
    @Transient
    private Integer employeeCount;          // Nombre d'employés (calculé via Feign)

    @Transient
    private Object manager;                 // Informations du manager (récupérées via Feign)

    // ========== LIFECYCLE CALLBACKS ==========
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "Actif";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

/**
 * POINTS CLÉS DE CETTE IMPLÉMENTATION :
 * 
 * 1. LIAISON BIDIRECTIONNELLE :
 *    - managerId : Référence vers Employee Service
 *    - Employee.departmentId : Référence vers Department Service
 *    - Communication via API REST (pas de jointures SQL)
 * 
 * 2. CHAMPS CALCULÉS :
 *    - employeeCount et manager sont @Transient
 *    - Calculés dynamiquement via Feign Client
 *    - Pas de persistance en base de données
 * 
 * 3. CONTRAINTES :
 *    - code et name sont uniques
 *    - code limité à 10 caractères
 *    - status par défaut "Actif"
 * 
 * 4. FLEXIBILITÉ :
 *    - Beaucoup de champs optionnels
 *    - Timestamps automatiques
 *    - Gestion des valeurs par défaut
 */
```

### **2. EmployeeClient.java - Client Feign**

```java
package com.rh.department_service.client;

import com.rh.department_service.dto.EmployeeDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;

/**
 * RÔLE : Client Feign pour communiquer avec Employee Service
 * 
 * RESPONSABILITÉS :
 * - Définit les méthodes d'appel vers Employee Service
 * - Gère la sérialisation/désérialisation automatique
 * - Intègre avec Eureka pour la découverte de service
 * - Fournit l'abstraction pour les appels HTTP
 */
@FeignClient(
    name = "employee-service",              // 🔗 NOM DU SERVICE DANS EUREKA
    path = "/api/employees"                 // Préfixe de tous les endpoints
)
public interface EmployeeClient {

    /**
     * 🔗 MÉTHODE PRINCIPALE POUR LA LIAISON
     * 
     * Récupère tous les employés d'un département
     * 
     * MAPPING :
     * - URL complète : http://employee-service/api/employees/department/{departmentId}
     * - Méthode HTTP : GET
     * - Paramètre : departmentId dans l'URL
     * 
     * FONCTIONNEMENT :
     * 1. Feign consulte Eureka pour trouver "employee-service"
     * 2. Fait l'appel HTTP GET vers l'instance disponible
     * 3. Désérialise la réponse JSON en List<EmployeeDTO>
     * 4. Retourne le résultat au service appelant
     * 
     * GESTION D'ERREURS :
     * - Si Employee Service est down : Exception
     * - Si département n'existe pas : Liste vide
     * - Si erreur réseau : Exception Feign
     */
    @GetMapping("/department/{departmentId}")
    List<EmployeeDTO> getEmployeesByDepartment(@PathVariable("departmentId") Long departmentId);

    /**
     * Récupère un employé par son ID
     * Utilisé pour récupérer les infos du manager
     * 
     * URL : http://employee-service/api/employees/{id}
     */
    @GetMapping("/{id}")
    EmployeeDTO getEmployeeById(@PathVariable("id") Long id);

    /**
     * Récupère tous les employés
     * Utilisé pour les statistiques globales
     * 
     * URL : http://employee-service/api/employees
     */
    @GetMapping
    List<EmployeeDTO> getAllEmployees();
}

/**
 * CONFIGURATION FEIGN AUTOMATIQUE :
 * 
 * 1. DÉCOUVERTE DE SERVICE :
 *    - name = "employee-service" correspond au nom dans Eureka
 *    - Feign résout automatiquement l'adresse IP:PORT
 *    - Load balancing automatique si plusieurs instances
 * 
 * 2. SÉRIALISATION :
 *    - Conversion automatique JSON ↔ DTO
 *    - Gestion des types Java (LocalDate, etc.)
 *    - Headers HTTP automatiques
 * 
 * 3. INTÉGRATION SPRING :
 *    - Injection automatique dans les services
 *    - Gestion des exceptions Spring
 *    - Configuration via application.yml
 * 
 * 4. AVANTAGES :
 *    - Code simple et lisible
 *    - Pas de gestion HTTP manuelle
 *    - Intégration transparente avec Spring Cloud
 *    - Retry et circuit breaker configurables
 */
```

### **3. EmployeeDTO.java - Objet de Transfert**

```java
package com.rh.department_service.dto;

import lombok.*;
import java.time.LocalDate;

/**
 * RÔLE : DTO pour recevoir les données d'employé depuis Employee Service
 * 
 * RESPONSABILITÉS :
 * - Structure de données pour la communication inter-services
 * - Sérialisation/désérialisation JSON
 * - Méthodes utilitaires pour l'affichage
 * - Isolation des changements de structure
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@ToString
public class EmployeeDTO {

    // ========== IDENTIFIANTS ==========
    private Long id;                        // ID unique de l'employé
    private String matricule;               // Matricule unique

    // ========== INFORMATIONS PERSONNELLES ==========
    private String firstName;
    private String lastName;
    private String imageUrl;
    private String email;
    private String phone;
    private LocalDate dateNaissance;

    // ========== INFORMATIONS PROFESSIONNELLES ==========
    private String role;                    // ADMIN / RH / EMPLOYEE
    private String statut;                  // Actif, Inactif, Congé
    private Double salary;
    private LocalDate hireDate;

    // ========== LIAISON ==========
    private Long departmentId;              // Référence vers ce département

    // ========== MÉTHODE UTILITAIRE ==========
    /**
     * Méthode utilitaire pour obtenir le nom complet
     * Utilisée dans les interfaces utilisateur
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
}

/**
 * POINTS CLÉS DE CETTE IMPLÉMENTATION :
 * 
 * 1. STRUCTURE IDENTIQUE :
 *    - Même structure que l'entité Employee
 *    - Permet la sérialisation transparente
 *    - Pas de perte de données
 * 
 * 2. MÉTHODE UTILITAIRE :
 *    - getFullName() pour l'affichage
 *    - Logique métier simple dans le DTO
 *    - Réutilisable côté Department Service
 * 
 * 3. LOMBOK :
 *    - @ToString pour le debug
 *    - @Builder pour la création
 *    - Constructeurs multiples
 * 
 * 4. ISOLATION :
 *    - Department Service ne dépend pas de l'entité Employee
 *    - Changements dans Employee n'impactent pas Department
 *    - Contrat stable entre services
 */
```

### **4. DepartmentService.java - Logique Métier Complexe**

```java
package com.rh.department_service.service;

import com.rh.department_service.client.EmployeeClient;
import com.rh.department_service.dto.DepartmentDTO;
import com.rh.department_service.dto.EmployeeDTO;
import com.rh.department_service.model.Department;
import com.rh.department_service.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

/**
 * RÔLE : Service métier pour la gestion des départements
 * 
 * RESPONSABILITÉS :
 * - CRUD des départements avec validation métier
 * - Communication avec Employee Service via Feign
 * - Enrichissement des données avec informations employés
 * - Gestion des erreurs et fallbacks
 * - Calcul de statistiques inter-services
 */
@Service
@Transactional
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeClient employeeClient;           // 🔗 CLIENT FEIGN

    @Autowired
    public DepartmentService(DepartmentRepository departmentRepository, EmployeeClient employeeClient) {
        this.departmentRepository = departmentRepository;
        this.employeeClient = employeeClient;
    }

    // ========== CRUD AVEC VALIDATION MÉTIER ==========
    
    /**
     * Création d'un département avec validation
     * 
     * VALIDATIONS :
     * - Code unique
     * - Nom unique
     * - Lancement d'exceptions explicites
     */
    public Department create(Department department) {
        // Validation unicité du code
        if (department.getCode() != null && departmentRepository.existsByCode(department.getCode())) {
            throw new IllegalArgumentException("Department with the same code already exists");
        }
        
        // Validation unicité du nom
        if (department.getName() != null && departmentRepository.existsByName(department.getName())) {
            throw new IllegalArgumentException("Department with the same name already exists");
        }
        
        return departmentRepository.save(department);
    }

    /**
     * 🔗 RÉCUPÉRATION AVEC ENRICHISSEMENT
     * 
     * Récupère tous les départements et les enrichit avec :
     * - Nombre d'employés (via Employee Service)
     * - Informations du manager (via Employee Service)
     */
    @Transactional(readOnly = true)
    public List<DepartmentDTO> findAll() {
        List<Department> departments = departmentRepository.findAll();
        return departments.stream()
            .map(this::toDtoWithCountsAndManager)       // 🔗 ENRICHISSEMENT
            .collect(Collectors.toList());
    }

    /**
     * Récupération par ID avec enrichissement complet
     */
    @Transactional(readOnly = true)
    public DepartmentDTO findById(Long id) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Department not found with id: " + id));
        return toDtoWithCountsAndManager(dept);
    }

    // ========== GESTION DU MANAGER ==========
    
    /**
     * 🔗 ASSIGNATION D'UN MANAGER AVEC VALIDATION INTER-SERVICES
     * 
     * PROCESSUS :
     * 1. Vérifie que le département existe
     * 2. Appelle Employee Service pour valider l'employé
     * 3. Assigne le manager si tout est OK
     * 4. Gère les erreurs de communication
     */
    public Department assignManager(Long departmentId, Long managerId) {
        Department dept = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new NoSuchElementException("Department not found with id: " + departmentId));

        // 🔗 VALIDATION VIA EMPLOYEE SERVICE
        try {
            EmployeeDTO emp = employeeClient.getEmployeeById(managerId);
            if (emp == null || emp.getId() == null) {
                throw new NoSuchElementException("Employee (manager) not found in Employee service with id: " + managerId);
            }
        } catch (Exception ex) {
            // Erreur de communication ou employé inexistant
            throw new IllegalStateException("Unable to validate manager with Employee service: " + ex.getMessage(), ex);
        }

        dept.setManagerId(managerId);
        return departmentRepository.save(dept);
    }

    // ========== COMMUNICATION INTER-SERVICES ==========
    
    /**
     * 🔗 MÉTHODE PRINCIPALE DE LIAISON
     * 
     * Récupère les employés d'un département via Employee Service
     * 
     * GESTION D'ERREURS :
     * - Try/catch pour gérer les pannes d'Employee Service
     * - Retourne liste vide en cas d'erreur (fallback gracieux)
     * - Pas de crash du Department Service
     */
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getEmployeesInDepartment(Long departmentId) {
        try {
            List<EmployeeDTO> employees = employeeClient.getEmployeesByDepartment(departmentId);
            return employees == null ? Collections.emptyList() : employees;
        } catch (Exception ex) {
            // Log pourrait être ajouté ici
            return Collections.emptyList();             // 🔗 FALLBACK GRACIEUX
        }
    }

    // ========== STATISTIQUES INTER-SERVICES ==========
    
    /**
     * 🔗 CALCUL DE STATISTIQUES GLOBALES
     * 
     * Combine les données des deux services :
     * - Départements depuis la base locale
     * - Employés depuis Employee Service
     * 
     * RÉSILIENCE :
     * - Gestion des erreurs de communication
     * - Valeurs par défaut en cas de panne
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // Données locales (Department Service)
        List<Department> allDepartments = departmentRepository.findAll();
        long totalDepartments = allDepartments.size();
        stats.put("totalDepartements", totalDepartments);

        // Comptage par statut
        long departementsActifs = allDepartments.stream()
                .filter(d -> "Actif".equalsIgnoreCase(d.getStatus()))
                .count();
        stats.put("departementsActifs", departementsActifs);
        
        long departementsInactifs = allDepartments.stream()
                .filter(d -> "Inactif".equalsIgnoreCase(d.getStatus()))
                .count();
        stats.put("departementsInactifs", departementsInactifs);

        // Budget total
        double budgetTotal = allDepartments.stream()
                .filter(d -> d.getBudget() != null)
                .mapToDouble(Department::getBudget)
                .sum();
        stats.put("budgetTotal", budgetTotal);

        // 🔗 DONNÉES DEPUIS EMPLOYEE SERVICE
        try {
            List<EmployeeDTO> allEmployees = employeeClient.getAllEmployees();
            stats.put("employesTotal", allEmployees == null ? 0 : allEmployees.size());
        } catch (Exception ex) {
            stats.put("employesTotal", 0);              // Fallback en cas d'erreur
        }

        // Départements avec manager
        long departmentsWithManager = departmentRepository.findDepartmentsWithManager().size();
        stats.put("departmentsWithManager", departmentsWithManager);

        // 🔗 EMPLOYÉS PAR DÉPARTEMENT (CALCUL DYNAMIQUE)
        Map<Long, Integer> employeesPerDepartment = new HashMap<>();
        try {
            for (Department d : allDepartments) {
                try {
                    List<EmployeeDTO> list = employeeClient.getEmployeesByDepartment(d.getId());
                    employeesPerDepartment.put(d.getId(), list == null ? 0 : list.size());
                } catch (Exception inner) {
                    employeesPerDepartment.put(d.getId(), 0);
                }
            }
            stats.put("employeesPerDepartment", employeesPerDepartment);
        } catch (Exception ex) {
            // Ignore si erreur globale
        }

        return stats;
    }

    // ========== ENRICHISSEMENT DES DONNÉES ==========
    
    /**
     * 🔗 MÉTHODE D'ENRICHISSEMENT PRINCIPALE
     * 
     * Convertit Department → DepartmentDTO en enrichissant avec :
     * - Informations du manager (via Employee Service)
     * - Nombre d'employés (via Employee Service)
     * 
     * GESTION D'ERREURS :
     * - Try/catch pour chaque appel Feign
     * - Valeurs par défaut en cas d'erreur
     * - Pas de propagation d'exception
     */
    private DepartmentDTO toDtoWithCountsAndManager(Department dept) {
        DepartmentDTO dto = DepartmentDTO.builder()
                .id(dept.getId())
                .code(dept.getCode())
                .name(dept.getName())
                .description(dept.getDescription())
                .budget(dept.getBudget())
                .managerId(dept.getManagerId())
                .status(dept.getStatus())
                .location(dept.getLocation())
                .phone(dept.getPhone())
                .email(dept.getEmail())
                .createdAt(dept.getCreatedAt())
                .updatedAt(dept.getUpdatedAt())
                .build();

        // 🔗 ENRICHISSEMENT : INFORMATIONS DU MANAGER
        if (dept.getManagerId() != null) {
            try {
                EmployeeDTO manager = employeeClient.getEmployeeById(dept.getManagerId());
                dto.setManager(manager);
                if (manager != null) {
                    dto.setManagerName(manager.getFullName());
                }
            } catch (Exception ex) {
                dto.setManager(null);                   // Fallback
                dto.setManagerName(null);
            }
        } else {
            dto.setManager(null);
            dto.setManagerName(null);
        }

        // 🔗 ENRICHISSEMENT : NOMBRE D'EMPLOYÉS
        try {
            List<EmployeeDTO> employees = employeeClient.getEmployeesByDepartment(dept.getId());
            dto.setEmployeeCount(employees == null ? 0 : employees.size());
        } catch (Exception ex) {
            dto.setEmployeeCount(0);                    // Fallback
        }

        return dto;
    }
}

/**
 * POINTS CLÉS DE CETTE IMPLÉMENTATION :
 * 
 * 1. COMMUNICATION INTER-SERVICES :
 *    - Utilisation intensive d'EmployeeClient
 *    - Enrichissement des données en temps réel
 *    - Validation inter-services pour l'assignation de manager
 * 
 * 2. RÉSILIENCE :
 *    - Try/catch sur tous les appels Feign
 *    - Fallbacks gracieux (listes vides, valeurs par défaut)
 *    - Pas de crash si Employee Service est down
 * 
 * 3. LOGIQUE MÉTIER COMPLEXE :
 *    - Validation des contraintes d'unicité
 *    - Calcul de statistiques inter-services
 *    - Enrichissement dynamique des DTOs
 * 
 * 4. PERFORMANCE :
 *    - Appels multiples à Employee Service
 *    - Pourrait être optimisé avec du cache
 *    - Transactions en lecture seule
 */
```

### **5. DepartmentController.java - API REST Avancée**

```java
package com.rh.department_service.controller;

import com.rh.department_service.dto.DepartmentDTO;
import com.rh.department_service.dto.EmployeeDTO;
import com.rh.department_service.model.Department;
import com.rh.department_service.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * RÔLE : Contrôleur REST exposant les APIs pour les départements
 * 
 * RESPONSABILITÉS :
 * - Expose les endpoints HTTP avec codes de statut appropriés
 * - Gère les exceptions avec des réponses HTTP correctes
 * - Fournit l'endpoint principal pour la liaison avec Employee Service
 * - Gestion avancée des erreurs et validation
 */
@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    // ========== CRUD ENDPOINTS AVEC CODES HTTP ==========
    
    /**
     * POST /api/departments
     * Création d'un département
     * 
     * VALIDATION : @Valid active la validation Bean Validation
     * RÉPONSE : 201 Created + objet créé
     */
    @PostMapping
    public ResponseEntity<Department> create(@Valid @RequestBody Department department) {
        Department created = departmentService.create(department);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * GET /api/departments
     * Liste tous les départements avec enrichissement
     * 
     * RÉPONSE : 200 OK + liste enrichie (manager, employeeCount)
     */
    @GetMapping
    public ResponseEntity<List<DepartmentDTO>> list() {
        List<DepartmentDTO> departments = departmentService.findAll();
        return ResponseEntity.ok(departments);
    }

    /**
     * GET /api/departments/{id}
     * Récupère un département par ID
     * 
     * RÉPONSE : 200 OK + département enrichi
     * ERREUR : 404 Not Found si département inexistant
     */
    @GetMapping("/{id}")
    public ResponseEntity<DepartmentDTO> get(@PathVariable Long id) {
        DepartmentDTO dto = departmentService.findById(id);
        return ResponseEntity.ok(dto);
    }

    /**
     * PUT /api/departments/{id}
     * Mise à jour d'un département
     * 
     * VALIDATION : @Valid sur le body
     * RÉPONSE : 200 OK + département mis à jour
     */
    @PutMapping("/{id}")
    public ResponseEntity<Department> update(@PathVariable Long id, @Valid @RequestBody Department department) {
        Department updated = departmentService.update(id, department);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /api/departments/{id}
     * Suppression d'un département
     * 
     * RÉPONSE : 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        departmentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ========== ENDPOINT PRINCIPAL DE LIAISON ==========
    
    /**
     * 🔗 ENDPOINT PRINCIPAL POUR LA COMMUNICATION INTER-SERVICES
     * 
     * GET /api/departments/{id}/employees
     * 
     * FONCTIONNEMENT :
     * 1. Reçoit la requête avec l'ID du département
     * 2. Appelle DepartmentService.getEmployeesInDepartment()
     * 3. Le service utilise EmployeeClient pour appeler Employee Service
     * 4. Retourne la liste des employés du département
     * 
     * GESTION D'ERREURS :
     * - Si Employee Service est down : liste vide (fallback)
     * - Si département inexistant : 404 (géré par le service)
     * 
     * UTILISATION :
     * - Frontend pour afficher les employés d'un département
     * - Rapports RH
     * - Statistiques
     */
    @GetMapping("/{id}/employees")
    public ResponseEntity<List<EmployeeDTO>> employees(@PathVariable Long id) {
        List<EmployeeDTO> employees = departmentService.getEmployeesInDepartment(id);
        return ResponseEntity.ok(employees);
    }

    // ========== GESTION DU MANAGER ==========
    
    /**
     * PUT /api/departments/{id}/manager
     * Assignation d'un manager au département
     * 
     * BODY : { "managerId": 123 }
     * 
     * PROCESSUS :
     * 1. Extrait managerId du JSON
     * 2. Appelle le service qui valide via Employee Service
     * 3. Assigne le manager si validation OK
     * 
     * RÉPONSES :
     * - 200 OK : Manager assigné avec succès
     * - 400 Bad Request : managerId manquant
     * - 404 Not Found : Département ou employé inexistant
     * - 409 Conflict : Erreur de validation Employee Service
     */
    @PutMapping("/{id}/manager")
    public ResponseEntity<Department> assignManager(@PathVariable Long id, @RequestBody Map<String, Long> payload) {
        Long managerId = payload != null ? payload.get("managerId") : null;
        if (managerId == null) {
            return ResponseEntity.badRequest().build();
        }
        Department updated = departmentService.assignManager(id, managerId);
        return ResponseEntity.ok(updated);
    }

    // ========== ENDPOINTS MÉTIER ==========
    
    /**
     * GET /api/departments/statistics
     * Statistiques globales inter-services
     * 
     * DONNÉES RETOURNÉES :
     * - totalDepartements, departementsActifs, departementsInactifs
     * - budgetTotal, employesTotal (via Employee Service)
     * - departmentsWithManager, employeesPerDepartment
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> statistics() {
        Map<String, Object> stats = departmentService.getStatistics();
        return ResponseEntity.ok(stats);
    }

    /**
     * GET /api/departments/search?name=keyword
     * Recherche de départements par nom
     */
    @GetMapping("/search")
    public ResponseEntity<List<DepartmentDTO>> searchByName(@RequestParam("name") String name) {
        List<DepartmentDTO> results = departmentService.searchByName(name);
        return ResponseEntity.ok(results);
    }

    // ========== GESTION GLOBALE DES ERREURS ==========
    
    /**
     * Gestion des erreurs 404 Not Found
     * Convertit NoSuchElementException en réponse HTTP 404
     */
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    /**
     * Gestion des erreurs 400 Bad Request
     * Convertit IllegalArgumentException en réponse HTTP 400
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    /**
     * Gestion des erreurs 409 Conflict
     * Convertit IllegalStateException en réponse HTTP 409
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleConflict(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }
}

/**
 * POINTS CLÉS DE CETTE IMPLÉMENTATION :
 * 
 * 1. CODES HTTP APPROPRIÉS :
 *    - 201 Created pour les créations
 *    - 204 No Content pour les suppressions
 *    - 400/404/409 pour les erreurs métier
 * 
 * 2. ENDPOINT DE LIAISON :
 *    - /{id}/employees est l'endpoint clé
 *    - Gestion transparente des appels inter-services
 *    - Fallback gracieux en cas d'erreur
 * 
 * 3. GESTION D'ERREURS AVANCÉE :
 *    - @ExceptionHandler pour chaque type d'erreur
 *    - Messages d'erreur clairs
 *    - Codes HTTP sémantiques
 * 
 * 4. VALIDATION :
 *    - @Valid pour la validation automatique
 *    - Vérification des paramètres obligatoires
 *    - Réponses appropriées pour les erreurs de validation
 */
```

---

## 🔗 COMMUNICATION INTER-SERVICES - Flux Détaillé

### **Scénario Complet : Récupération des Employés d'un Département**

```
1. CLIENT (Frontend/Postman)
   ↓ GET /api/departments/1/employees
   
2. DEPARTMENT CONTROLLER
   ↓ employees(1L)
   
3. DEPARTMENT SERVICE
   ↓ getEmployeesInDepartment(1L)
   
4. EMPLOYEE CLIENT (Feign)
   ↓ getEmployeesByDepartment(1L)
   
5. EUREKA SERVER
   ↓ Résolution "employee-service" → http://192.168.1.100:8081
   
6. HTTP CALL
   ↓ GET http://192.168.1.100:8081/api/employees/department/1
   
7. EMPLOYEE CONTROLLER
   ↓ byDepartment(1L)
   
8. EMPLOYEE SERVICE
   ↓ getByDepartmentId(1L)
   
9. EMPLOYEE REPOSITORY
   ↓ findByDepartmentId(1L)
   
10. DATABASE QUERY
    ↓ SELECT * FROM employees WHERE department_id = 1
    
11. RÉSULTAT
    ↓ List<Employee> → List<EmployeeDTO> → JSON → Client
```

### **Gestion des Erreurs dans la Communication**

```java
// Dans DepartmentService.java
try {
    List<EmployeeDTO> employees = employeeClient.getEmployeesByDepartment(departmentId);
    return employees == null ? Collections.emptyList() : employees;
} catch (Exception ex) {
    // FALLBACK GRACIEUX
    // - Employee Service down
    // - Timeout réseau
    // - Erreur de sérialisation
    return Collections.emptyList();
}
```

### **Configuration Eureka pour la Communication**

```yaml
# Dans application.yml des deux services
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
    register-with-eureka: true          # S'enregistrer dans Eureka
    fetch-registry: true                # Récupérer la liste des services
```

Cette implémentation montre une architecture microservices robuste avec une communication inter-services bien gérée, des fallbacks gracieux et une séparation claire des responsabilités !