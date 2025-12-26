# Structure Détaillée du Auth Service

## 📁 Architecture Complète du Auth Service

```
auth-service/
├── src/
│   ├── main/
│   │   ├── java/com/rh/auth_service/
│   │   │   ├── AuthServiceApplication.java          # Point d'entrée principal
│   │   │   ├── controller/                          # Couche présentation (REST API)
│   │   │   │   ├── AuthController.java              # Endpoints authentification
│   │   │   │   └── UserController.java              # Endpoints gestion utilisateurs
│   │   │   ├── service/                             # Couche logique métier
│   │   │   │   ├── AuthService.java                 # Services d'authentification
│   │   │   │   └── UserService.java                 # Services gestion utilisateurs
│   │   │   ├── repository/                          # Couche accès aux données
│   │   │   │   ├── UserRepository.java              # Repository utilisateurs
│   │   │   │   ├── RoleRepository.java              # Repository rôles
│   │   │   │   └── PlainPasswordRepository.java     # Repository mots de passe
│   │   │   ├── model/                               # Entités JPA
│   │   │   │   ├── UserAccount.java                 # Entité utilisateur
│   │   │   │   ├── Role.java                        # Entité rôle
│   │   │   │   └── PlainPassword.java               # Entité mot de passe temporaire
│   │   │   ├── dto/                                 # Objets de transfert de données
│   │   │   │   ├── LoginRequest.java                # DTO requête connexion
│   │   │   │   ├── RegisterRequest.java             # DTO requête inscription
│   │   │   │   ├── JwtResponse.java                 # DTO réponse JWT
│   │   │   │   ├── MessageResponse.java             # DTO message générique
│   │   │   │   ├── UserDTO.java                     # DTO utilisateur
│   │   │   │   ├── UserProfileDTO.java              # DTO profil utilisateur
│   │   │   │   ├── ChangePasswordRequest.java       # DTO changement mot de passe
│   │   │   │   ├── UpdateProfileRequest.java        # DTO mise à jour profil
│   │   │   │   ├── UpdateUserRequest.java           # DTO mise à jour utilisateur
│   │   │   │   └── UserStatisticsDTO.java           # DTO statistiques utilisateur
│   │   │   ├── security/                            # Configuration sécurité
│   │   │   │   ├── JwtUtils.java                    # Utilitaires JWT
│   │   │   │   ├── UserDetailsImpl.java             # Implémentation UserDetails
│   │   │   │   ├── UserDetailsServiceImpl.java      # Service UserDetails
│   │   │   │   ├── AuthTokenFilter.java             # Filtre validation JWT
│   │   │   │   └── AuthEntryPointJwt.java           # Point d'entrée auth
│   │   │   ├── config/                              # Configuration Spring
│   │   │   │   ├── SecurityConfig.java              # Configuration sécurité
│   │   │   │   └── DataInitializer.java             # Initialisation données
│   │   │   ├── client/                              # Clients Feign
│   │   │   │   └── EmployeeClient.java              # Client Employee Service
│   │   │   └── exception/                           # Gestion des erreurs
│   │   │       ├── UserNotFoundException.java       # Exception utilisateur non trouvé
│   │   │       ├── InvalidCredentialsException.java # Exception identifiants invalides
│   │   │       └── GlobalExceptionHandler.java      # Gestionnaire global d'erreurs
│   │   └── resources/
│   │       ├── application.yml                      # Configuration locale
│   │       ├── bootstrap.yml                        # Configuration bootstrap
│   │       └── db/migration/                        # Scripts Flyway (optionnel)
│   └── test/
│       └── java/com/rh/auth_service/
│           ├── controller/                          # Tests contrôleurs
│           ├── service/                             # Tests services
│           ├── repository/                          # Tests repositories
│           └── integration/                         # Tests d'intégration
├── pom.xml                                          # Dépendances Maven
├── Dockerfile                                       # Image Docker
└── README.md                                        # Documentation
```

---

## 🎯 Rôle Détaillé de Chaque Répertoire

### **📂 controller/ - Couche Présentation**

#### **Responsabilité :** Exposition des APIs REST et gestion des requêtes HTTP

#### **AuthController.java**
```java
/**
 * RÔLE : Gestion des endpoints d'authentification
 * 
 * RESPONSABILITÉS :
 * - Réception des requêtes de connexion/déconnexion
 * - Validation des données d'entrée (annotations @Valid)
 * - Délégation vers la couche service
 * - Formatage des réponses HTTP
 * - Gestion des codes de statut HTTP
 * 
 * ENDPOINTS EXPOSÉS :
 * - POST /api/auth/login        → Connexion utilisateur
 * - POST /api/auth/register     → Inscription utilisateur  
 * - POST /api/auth/refresh      → Refresh du token JWT
 * - POST /api/auth/logout       → Déconnexion utilisateur
 * - POST /api/auth/validate     → Validation token JWT
 * - POST /api/auth/forgot       → Mot de passe oublié
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    // Implémentation des endpoints d'authentification
}
```

#### **UserController.java**
```java
/**
 * RÔLE : Gestion des endpoints de gestion des utilisateurs
 * 
 * RESPONSABILITÉS :
 * - CRUD des comptes utilisateurs
 * - Gestion des profils utilisateurs
 * - Administration des rôles et permissions
 * - Statistiques et rapports utilisateurs
 * 
 * ENDPOINTS EXPOSÉS :
 * - GET /api/users              → Liste des utilisateurs
 * - GET /api/users/{id}         → Détails utilisateur
 * - PUT /api/users/{id}         → Mise à jour utilisateur
 * - DELETE /api/users/{id}      → Suppression utilisateur
 * - GET /api/users/profile      → Profil utilisateur connecté
 * - PUT /api/users/profile      → Mise à jour profil
 * - POST /api/users/{id}/roles  → Attribution rôles
 * - GET /api/users/statistics   → Statistiques utilisateurs
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
    // Implémentation des endpoints de gestion utilisateurs
}
```

---

### **📂 service/ - Couche Logique Métier**

#### **Responsabilité :** Implémentation de la logique métier et des règles de gestion

#### **AuthService.java**
```java
/**
 * RÔLE : Logique métier d'authentification et autorisation
 * 
 * RESPONSABILITÉS :
 * - Validation des identifiants utilisateur
 * - Génération et gestion des tokens JWT
 * - Gestion des sessions utilisateur
 * - Implémentation des règles de sécurité
 * - Audit des connexions
 * - Gestion du refresh des tokens
 * 
 * MÉTHODES PRINCIPALES :
 * - authenticateUser()     → Authentification complète
 * - generateJwtToken()     → Génération token JWT
 * - refreshToken()         → Renouvellement token
 * - validateToken()        → Validation token
 * - logoutUser()          → Déconnexion sécurisée
 * - resetPassword()       → Réinitialisation mot de passe
 */
@Service
@Transactional
public class AuthService {
    // Logique d'authentification et sécurité
}
```

#### **UserService.java**
```java
/**
 * RÔLE : Logique métier de gestion des utilisateurs
 * 
 * RESPONSABILITÉS :
 * - CRUD des comptes utilisateurs
 * - Validation des données utilisateur
 * - Gestion des rôles et permissions
 * - Chiffrement des mots de passe
 * - Génération de rapports utilisateurs
 * - Communication avec Employee Service
 * 
 * MÉTHODES PRINCIPALES :
 * - createUser()           → Création utilisateur
 * - updateUser()           → Mise à jour utilisateur
 * - deleteUser()           → Suppression utilisateur
 * - assignRole()           → Attribution rôle
 * - changePassword()       → Changement mot de passe
 * - getUserStatistics()    → Statistiques utilisateurs
 */
@Service
@Transactional
public class UserService {
    // Logique de gestion des utilisateurs
}
```

---

### **📂 repository/ - Couche Accès aux Données**

#### **Responsabilité :** Interface avec la base de données et requêtes JPA

#### **UserRepository.java**
```java
/**
 * RÔLE : Accès aux données des utilisateurs
 * 
 * RESPONSABILITÉS :
 * - Requêtes CRUD sur la table user_accounts
 * - Requêtes de recherche et filtrage
 * - Requêtes d'agrégation et statistiques
 * - Gestion des relations avec les rôles
 * 
 * MÉTHODES PRINCIPALES :
 * - findByUsername()           → Recherche par nom utilisateur
 * - findByEmail()              → Recherche par email
 * - existsByUsername()         → Vérification existence username
 * - existsByEmail()            → Vérification existence email
 * - findByRoles()              → Recherche par rôle
 * - countByEnabled()           → Comptage utilisateurs actifs
 * - findByLastLoginBetween()   → Recherche par période connexion
 */
@Repository
public interface UserRepository extends JpaRepository<UserAccount, Long> {
    // Requêtes personnalisées pour les utilisateurs
}
```

#### **RoleRepository.java**
```java
/**
 * RÔLE : Accès aux données des rôles
 * 
 * RESPONSABILITÉS :
 * - Requêtes CRUD sur la table roles
 * - Gestion des permissions par rôle
 * - Requêtes de recherche de rôles
 * 
 * MÉTHODES PRINCIPALES :
 * - findByName()               → Recherche par nom de rôle
 * - findAllByOrderByName()     → Liste triée des rôles
 * - existsByName()             → Vérification existence rôle
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    // Requêtes pour la gestion des rôles
}
```

---

### **📂 model/ - Entités JPA**

#### **Responsabilité :** Représentation des données et mapping objet-relationnel

#### **UserAccount.java**
```java
/**
 * RÔLE : Entité principale représentant un compte utilisateur
 * 
 * RESPONSABILITÉS :
 * - Mapping avec la table user_accounts
 * - Définition des relations JPA
 * - Contraintes de validation
 * - Gestion des timestamps automatiques
 * 
 * ATTRIBUTS PRINCIPAUX :
 * - id                 → Clé primaire
 * - username           → Nom d'utilisateur unique
 * - email              → Email unique
 * - password           → Mot de passe chiffré
 * - employeeId         → Référence vers Employee Service
 * - roles              → Relation Many-to-Many avec Role
 * - enabled            → Statut actif/inactif
 * - createdAt/updatedAt → Timestamps automatiques
 */
@Entity
@Table(name = "user_accounts")
public class UserAccount {
    // Définition de l'entité utilisateur
}
```

#### **Role.java**
```java
/**
 * RÔLE : Entité représentant un rôle utilisateur
 * 
 * RESPONSABILITÉS :
 * - Mapping avec la table roles
 * - Définition des types de rôles (enum)
 * - Gestion des permissions par rôle
 * 
 * ATTRIBUTS PRINCIPAUX :
 * - id                 → Clé primaire
 * - name               → Nom du rôle (enum RoleName)
 * - description        → Description du rôle
 * 
 * RÔLES DISPONIBLES :
 * - ROLE_RH           → Ressources Humaines
 * - ROLE_EMPLOYEE     → Employé standard
 * - ROLE_MANAGER      → Manager/Superviseur
 * - ROLE_ADMIN        → Administrateur système
 */
@Entity
@Table(name = "roles")
public class Role {
    // Définition de l'entité rôle
}
```

---

### **📂 dto/ - Objets de Transfert de Données**

#### **Responsabilité :** Structures de données pour les échanges API

#### **LoginRequest.java**
```java
/**
 * RÔLE : DTO pour les requêtes de connexion
 * 
 * RESPONSABILITÉS :
 * - Validation des données d'entrée
 * - Sérialisation/désérialisation JSON
 * - Documentation API (Swagger)
 * 
 * CHAMPS :
 * - username           → Nom d'utilisateur ou email
 * - password           → Mot de passe en clair
 * - rememberMe         → Option "Se souvenir de moi"
 */
public class LoginRequest {
    @NotBlank(message = "Username is required")
    private String username;
    
    @NotBlank(message = "Password is required")
    private String password;
}
```

#### **JwtResponse.java**
```java
/**
 * RÔLE : DTO pour les réponses d'authentification
 * 
 * RESPONSABILITÉS :
 * - Encapsulation des données de réponse JWT
 * - Informations utilisateur connecté
 * - Métadonnées de session
 * 
 * CHAMPS :
 * - token              → Token JWT d'accès
 * - refreshToken       → Token de renouvellement
 * - type               → Type de token (Bearer)
 * - id                 → ID utilisateur
 * - username           → Nom d'utilisateur
 * - email              → Email utilisateur
 * - roles              → Liste des rôles
 * - expiresIn          → Durée de validité
 */
public class JwtResponse {
    // Structure de réponse JWT complète
}
```

---

### **📂 security/ - Configuration Sécurité**

#### **Responsabilité :** Implémentation de la sécurité Spring Security et JWT

#### **JwtUtils.java**
```java
/**
 * RÔLE : Utilitaires pour la gestion des tokens JWT
 * 
 * RESPONSABILITÉS :
 * - Génération des tokens JWT
 * - Validation et parsing des tokens
 * - Extraction des informations utilisateur
 * - Gestion de l'expiration des tokens
 * 
 * MÉTHODES PRINCIPALES :
 * - generateJwtToken()         → Création token JWT
 * - validateJwtToken()         → Validation token
 * - getUserNameFromJwtToken()  → Extraction username
 * - getClaimsFromToken()       → Extraction claims
 * - isTokenExpired()           → Vérification expiration
 */
@Component
public class JwtUtils {
    // Logique complète de gestion JWT
}
```

#### **SecurityConfig.java**
```java
/**
 * RÔLE : Configuration principale de Spring Security
 * 
 * RESPONSABILITÉS :
 * - Configuration des filtres de sécurité
 * - Définition des règles d'autorisation
 * - Configuration CORS
 * - Gestion des exceptions de sécurité
 * 
 * CONFIGURATIONS :
 * - Endpoints publics/protégés
 * - Filtres JWT personnalisés
 * - Gestionnaires d'erreurs auth
 * - Encodage des mots de passe
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    // Configuration complète Spring Security
}
```

---

### **📂 config/ - Configuration Spring**

#### **Responsabilité :** Configuration des beans Spring et initialisation

#### **DataInitializer.java**
```java
/**
 * RÔLE : Initialisation des données de base
 * 
 * RESPONSABILITÉS :
 * - Création des rôles par défaut
 * - Création du compte administrateur
 * - Initialisation des données de référence
 * - Migration des données (si nécessaire)
 * 
 * DONNÉES INITIALISÉES :
 * - Rôles système (RH, EMPLOYEE, ADMIN)
 * - Compte admin par défaut
 * - Permissions de base
 */
@Component
public class DataInitializer implements CommandLineRunner {
    // Initialisation automatique des données
}
```

---

### **📂 client/ - Clients Feign**

#### **Responsabilité :** Communication avec les autres microservices

#### **EmployeeClient.java**
```java
/**
 * RÔLE : Client pour communiquer avec Employee Service
 * 
 * RESPONSABILITÉS :
 * - Récupération des données employé
 * - Validation de l'existence d'un employé
 * - Synchronisation des informations
 * 
 * MÉTHODES :
 * - getEmployee()              → Récupération employé par ID
 * - validateEmployeeExists()   → Vérification existence
 * - getEmployeeByEmail()       → Recherche par email
 */
@FeignClient(name = "employee-service")
public interface EmployeeClient {
    // Interface de communication avec Employee Service
}
```

---

### **📂 exception/ - Gestion des Erreurs**

#### **Responsabilité :** Gestion centralisée des exceptions

#### **GlobalExceptionHandler.java**
```java
/**
 * RÔLE : Gestionnaire global des exceptions
 * 
 * RESPONSABILITÉS :
 * - Capture des exceptions métier
 * - Formatage des réponses d'erreur
 * - Logging des erreurs
 * - Codes de statut HTTP appropriés
 * 
 * EXCEPTIONS GÉRÉES :
 * - UserNotFoundException
 * - InvalidCredentialsException
 * - TokenExpiredException
 * - ValidationException
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    // Gestion centralisée des erreurs
}
```

---

## 🔄 Flux de Données dans Auth Service

### **1. Flux d'Authentification**
```
Client → AuthController.login()
    ↓
AuthService.authenticateUser()
    ↓
UserRepository.findByUsername()
    ↓
JwtUtils.generateJwtToken()
    ↓
JwtResponse → Client
```

### **2. Flux de Validation JWT**
```
Gateway → AuthController.validate()
    ↓
JwtUtils.validateJwtToken()
    ↓
UserDetailsService.loadUserByUsername()
    ↓
TokenValidationResponse → Gateway
```

### **3. Flux de Gestion Utilisateur**
```
Client → UserController.createUser()
    ↓
UserService.createUser()
    ↓
UserRepository.save()
    ↓
EmployeeClient.createEmployee() (optionnel)
    ↓
UserDTO → Client
```

---

## 🎯 Responsabilités par Couche

### **Couche Controller**
- ✅ Validation des entrées HTTP
- ✅ Sérialisation/désérialisation JSON
- ✅ Gestion des codes de statut HTTP
- ✅ Documentation API (Swagger)

### **Couche Service**
- ✅ Logique métier et règles de gestion
- ✅ Orchestration des appels
- ✅ Gestion des transactions
- ✅ Communication inter-services

### **Couche Repository**
- ✅ Accès aux données
- ✅ Requêtes JPA personnalisées
- ✅ Gestion des relations
- ✅ Optimisation des performances

### **Couche Model**
- ✅ Mapping objet-relationnel
- ✅ Contraintes de validation
- ✅ Relations JPA
- ✅ Lifecycle callbacks

Cette architecture en couches assure une séparation claire des responsabilités et facilite la maintenance et les tests du Auth Service.