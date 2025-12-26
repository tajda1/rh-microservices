# Implémentation Employee Service & Department Serze

## 🏗️ Structure des Deux Microservices

```
employee-service/                    department-service/
├── src/main/java/                  ├── src/main/java/
│   └── com/rh/employee_service/    │   └── com/rh/department_service/
│       ├── EmployeeServiceApp.java │       ├── DepartmentServiceApp.java
│       ├── controller/             │       ├── controller/
│       ├── service/                │       ├── service/
│       ├── repository/             │       ├── repository/
│       ├── model/                  │       ├── model/
│       ├── dto/                    │       ├── dto/
│       └── client/                 │       └── client/
└── pom.xml                         └── pom.xml
```

---

## 👥 EMPLOYEE SERVICE - Implémentation Complète

### **1. EmployeeServiceApplication.java - Point d'Entrée**
```java
package com.rh.employee_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Application principale du service Employee
 * Gère tous les employés de l'entreprise
 */
@SpringBootApplication
@EnableEurekaClient      // S'enregistre dans Eureka
@EnableFeignClients      // Active les clients Feign pour communication inter-services
public class EmployeeServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeServiceApplication.class, args);
    }
}
```

### **2. model/Employee.java - Entité JPA**
```java
package com.rh.employee_service.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

/**
 * Entité Employee - Représente un employé dans la base de données
 */
@Entity
@Table(name = "employees")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 20)
    private String matricule;              // EMP20240001

    @NotBlank(message = "First name is required")
    @Column(nullable = false, length = 50)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Column(nullable = false, length = 50)
    private String lastName;

    @Email(message = "Invalid email format")
    @Column(unique = true, nullable = false)
    private String email;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
    @Column(nullable = false, length = 15)
    private String phone;

    @Past(message = "Birth date must be in the past")
    private LocalDate dateNaissance;

    @NotBlank(message = "Role is required")
    @Column(nullable = false, length = 50)
    private String role;                   // DEVELOPER, MANAGER, HR_SPECIALIST

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String statut = "Actif";       // Actif, Inactif, Congé

    @DecimalMin(value = "1500.0", message = "Minimum salary is 1500")
    @DecimalMax(value = "100000.0", message = "Maximum salary is 100000")
    @Column(nullable = false)
    private Double salary;

    @NotNull(message = "Hire date is required")
    @Column(nullable = false)
    private LocalDate hireDate;

    // LIAISON AVEC DEPARTMENT SERVICE
    @NotNull(message = "Department is required")
    @Column(nullable = false)
    private Long departmentId;             // Référence vers Department Service

    private String imageUrl;               // URL de la photo de profil

    @Column(updatable = false)
    private LocalDate createdAt;

    private LocalDate updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
        updatedAt = LocalDate.now();
        if (statut == null) {
            statut = "Actif";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDate.now();
    }

    // Méthodes utilitaires
    public String getFullName() {
        return firstName + " " + lastName;
    }

    public int getAge() {
        if (dateNaissance != null) {
            return LocalDate.now().getYear() - dateNaissance.getYear();
        }
        return 0;
    }

    public int getSeniority() {
        return LocalDate.now().getYear() - hireDate.getYear();
    }
}
```

### **3. dto/EmployeeDTO.java - Objet de Transfert**
```java
package com.rh.employee_service.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;

/**
 * DTO pour transporter les données d'employé
 * Version "propre" pour les APIs
 */
@Data
@Builder
public class EmployeeDTO {
    private Long id;
    private String matricule;
    private String firstName;
    private String lastName;
    private String fullName;               // Calculé : firstName + lastName
    private String email;
    private String phone;
    private LocalDate dateNaissance;
    private Integer age;                   // Calculé
    private String role;
    private String statut;
    private Double salary;
    private LocalDate hireDate;
    private Integer seniority;             // Calculé : années de service
    private Long departmentId;
    private String departmentName;         // Récupéré depuis Department Service
    private String imageUrl;
    private LocalDate createdAt;
    private LocalDate updatedAt;
}
```

### **4. dto/CreateEmployeeRequest.java - DTO de Création**
```java
package com.rh.employee_service.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/**
 * DTO pour créer un nouvel employé
 * Contient toutes les validations nécessaires
 */
@Data
public class CreateEmployeeRequest {

    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
    private String phone;

    @Past(message = "Birth date must be in the past")
    private LocalDate dateNaissance;

    @NotBlank(message = "Role is required")
    private String role;

    @NotNull(message = "Salary is required")
    @DecimalMin(value = "1500.0", message = "Minimum salary is 1500")
    @DecimalMax(value = "100000.0", message = "Maximum salary is 100000")
    private Double salary;

    private LocalDate hireDate;            // Optionnel, par défaut = aujourd'hui

    @NotNull(message = "Department is required")
    private Long departmentId;
}
```

### **5. repository/EmployeeRepository.java - Accès aux Données**
```java
package com.rh.employee_service.repository;

import com.rh.employee_service.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'accès aux données des employés
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // ========== REQUÊTES AUTOMATIQUES ==========
    
    Optional<Employee> findByEmail(String email);
    Optional<Employee> findByMatricule(String matricule);
    boolean existsByEmail(String email);
    boolean existsByMatricule(String matricule);
    
    // LIAISON AVEC DEPARTMENT SERVICE
    List<Employee> findByDepartmentId(Long departmentId);
    long countByDepartmentId(Long departmentId);
    
    List<Employee> findByStatut(String statut);
    List<Employee> findByRole(String role);

    // ========== REQUÊTES PERSONNALISÉES ==========
    
    /**
     * Recherche par mot-clé dans nom/prénom/email
     */
    @Query("SELECT e FROM Employee e WHERE " +
           "LOWER(e.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(e.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(e.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Employee> searchByKeyword(@Param("keyword") String keyword);

    /**
     * Recherche par critères multiples
     */
    @Query("SELECT e FROM Employee e WHERE " +
           "(:keyword IS NULL OR LOWER(e.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           " LOWER(e.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:role IS NULL OR e.role = :role) AND " +
           "(:departmentId IS NULL OR e.departmentId = :departmentId) AND " +
           "(:minSalary IS NULL OR e.salary >= :minSalary) AND " +
           "(:maxSalary IS NULL OR e.salary <= :maxSalary)")
    List<Employee> searchByCriteria(
        @Param("keyword") String keyword,
        @Param("role") String role,
        @Param("departmentId") Long departmentId,
        @Param("minSalary") Double minSalary,
        @Param("maxSalary") Double maxSalary
    );

    /**
     * Statistiques pour le département
     */
    @Query("SELECT AVG(e.salary) FROM Employee e WHERE e.departmentId = :departmentId AND e.statut = 'Actif'")
    Double getAverageSalaryByDepartment(@Param("departmentId") Long departmentId);

    @Query("SELECT COUNT(e) FROM Employee e WHERE e.departmentId = :departmentId AND e.statut = 'Actif'")
    Long getActiveEmployeeCountByDepartment(@Param("departmentId") Long departmentId);
}
```

### **6. service/EmployeeService.java - Logique Métier**
```java
package com.rh.employee_service.service;

import com.rh.employee_service.dto.*;
import com.rh.employee_service.model.Employee;
import com.rh.employee_service.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion des employés
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    /**
     * Création d'un nouvel employé
     */
    public EmployeeDTO createEmployee(CreateEmployeeRequest request) {
        log.info("Creating new employee: {}", request.getEmail());

        // 1. Validation unicité email
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists: " + request.getEmail());
        }

        // 2. Génération du matricule
        String matricule = generateMatricule();

        // 3. Création de l'entité
        Employee employee = Employee.builder()
            .matricule(matricule)
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .email(request.getEmail())
            .phone(request.getPhone())
            .dateNaissance(request.getDateNaissance())
            .role(request.getRole())
            .salary(request.getSalary())
            .hireDate(request.getHireDate() != null ? request.getHireDate() : LocalDate.now())
            .departmentId(request.getDepartmentId())
            .statut("Actif")
            .build();

        // 4. Sauvegarde
        Employee savedEmployee = employeeRepository.save(employee);

        log.info("Employee created successfully with ID: {}", savedEmployee.getId());
        return convertToDTO(savedEmployee);
    }

    /**
     * Récupération de tous les employés
     */
    @Transactional(readOnly = true)
    public Page<EmployeeDTO> getAllEmployees(Pageable pageable) {
        Page<Employee> employees = employeeRepository.findAll(pageable);
        return employees.map(this::convertToDTO);
    }

    /**
     * Récupération d'un employé par ID
     */
    @Transactional(readOnly = true)
    public EmployeeDTO getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
        return convertToDTO(employee);
    }

    /**
     * LIAISON AVEC DEPARTMENT SERVICE
     * Récupération des employés d'un département
     */
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getEmployeesByDepartment(Long departmentId) {
        log.info("Getting employees for department: {}", departmentId);
        
        List<Employee> employees = employeeRepository.findByDepartmentId(departmentId);
        return employees.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Mise à jour d'un employé
     */
    public EmployeeDTO updateEmployee(Long id, UpdateEmployeeRequest request) {
        Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));

        // Mise à jour des champs modifiables
        if (request.getFirstName() != null) {
            employee.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            employee.setLastName(request.getLastName());
        }
        if (request.getPhone() != null) {
            employee.setPhone(request.getPhone());
        }
        if (request.getSalary() != null) {
            employee.setSalary(request.getSalary());
        }
        if (request.getDepartmentId() != null) {
            employee.setDepartmentId(request.getDepartmentId());
        }

        Employee updatedEmployee = employeeRepository.save(employee);
        return convertToDTO(updatedEmployee);
    }

    /**
     * Suppression d'un employé
     */
    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new RuntimeException("Employee not found with id: " + id);
        }
        employeeRepository.deleteById(id);
        log.info("Employee deleted successfully: {}", id);
    }

    /**
     * Génération automatique du matricule
     */
    private String generateMatricule() {
        String prefix = "EMP";
        String year = String.valueOf(LocalDate.now().getYear());
        long count = employeeRepository.count() + 1;
        String sequence = String.format("%04d", count);
        return prefix + year + sequence; // EMP20240001
    }

    /**
     * Conversion Entity → DTO
     */
    private EmployeeDTO convertToDTO(Employee employee) {
        return EmployeeDTO.builder()
            .id(employee.getId())
            .matricule(employee.getMatricule())
            .firstName(employee.getFirstName())
            .lastName(employee.getLastName())
            .fullName(employee.getFullName())
            .email(employee.getEmail())
            .phone(employee.getPhone())
            .dateNaissance(employee.getDateNaissance())
            .age(employee.getAge())
            .role(employee.getRole())
            .statut(employee.getStatut())
            .salary(employee.getSalary())
            .hireDate(employee.getHireDate())
            .seniority(employee.getSeniority())
            .departmentId(employee.getDepartmentId())
            .imageUrl(employee.getImageUrl())
            .createdAt(employee.getCreatedAt())
            .updatedAt(employee.getUpdatedAt())
            .build();
    }
}
```

### **7. controller/EmployeeController.java - API REST**
```java
package com.rh.employee_service.controller;

import com.rh.employee_service.dto.*;
import com.rh.employee_service.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Contrôleur REST pour la gestion des employés
 */
@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * Création d'un nouvel employé
     */
    @PostMapping
    public ResponseEntity<EmployeeDTO> createEmployee(@Valid @RequestBody CreateEmployeeRequest request) {
        EmployeeDTO employee = employeeService.createEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(employee);
    }

    /**
     * Récupération de tous les employés avec pagination
     */
    @GetMapping
    public ResponseEntity<Page<EmployeeDTO>> getAllEmployees(Pageable pageable) {
        Page<EmployeeDTO> employees = employeeService.getAllEmployees(pageable);
        return ResponseEntity.ok(employees);
    }

    /**
     * Récupération d'un employé par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDTO> getEmployeeById(@PathVariable Long id) {
        EmployeeDTO employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(employee);
    }

    /**
     * ENDPOINT POUR DEPARTMENT SERVICE
     * Récupération des employés d'un département
     */
    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<EmployeeDTO>> getEmployeesByDepartment(@PathVariable Long departmentId) {
        List<EmployeeDTO> employees = employeeService.getEmployeesByDepartment(departmentId);
        return ResponseEntity.ok(employees);
    }

    /**
     * Mise à jour d'un employé
     */
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeDTO> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEmployeeRequest request) {
        EmployeeDTO employee = employeeService.updateEmployee(id, request);
        return ResponseEntity.ok(employee);
    }

    /**
     * Suppression d'un employé
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }
}
```

---

## 🏢 DEPARTMENT SERVICE - Implémentation Complète

### **1. DepartmentServiceApplication.java - Point d'Entrée**
```java
package com.rh.department_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Application principale du service Department
 * Gère l'organisation des départements
 */
@SpringBootApplication
@EnableEurekaClient      // S'enregistre dans Eureka
@EnableFeignClients      // Active Feign pour appeler Employee Service
public class DepartmentServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DepartmentServiceApplication.class, args);
    }
}
```

### **2. model/Department.java - Entité JPA**
```java
package com.rh.department_service.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entité Department - Représente un département dans la base de données
 */
@Entity
@Table(name = "departments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Code is required")
    @Column(nullable = false, unique = true, length = 10)
    private String code;                   // IT, RH, FIN, SALES

    @NotBlank(message = "Name is required")
    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @DecimalMin(value = "0.0", message = "Budget must be positive")
    private Double budget;

    // LIAISON AVEC EMPLOYEE SERVICE
    @Column(name = "manager_id")
    private Long managerId;                // Référence vers Employee Service

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "Actif";       // Actif, Inactif

    @Column(length = 100)
    private String location;               // Localisation physique

    @Column(length = 15)
    private String phone;

    @Email
    @Column(length = 100)
    private String email;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Champs calculés (non persistés)
    @Transient
    private Integer employeeCount;         // Nombre d'employés (calculé)

    @Transient
    private Object manager;                // Info du manager (récupérée via Feign)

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
```

### **3. dto/DepartmentDTO.java - Objet de Transfert**
```java
package com.rh.department_service.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO pour transporter les données de département
 */
@Data
@Builder
public class DepartmentDTO {
    private Long id;
    private String code;
    private String name;
    private String description;
    private Double budget;
    private Long managerId;
    private EmployeeDTO manager;           // Info complète du manager
    private String status;
    private String location;
    private String phone;
    private String email;
    private Integer employeeCount;         // Nombre d'employés
    private List<EmployeeDTO> employees;   // Liste des employés (optionnel)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### **4. client/EmployeeClient.java - Client Feign**
```java
package com.rh.department_service.client;

import com.rh.department_service.dto.EmployeeDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;

/**
 * Client Feign pour communiquer avec Employee Service
 * LIAISON ENTRE LES DEUX MICROSERVICES
 */
@FeignClient(
    name = "employee-service",           // Nom du service dans Eureka
    fallback = EmployeeClientFallback.class  // Fallback en cas d'erreur
)
public interface EmployeeClient {

    /**
     * Récupère un employé par son ID
     * Utilisé pour récupérer les infos du manager
     */
    @GetMapping("/api/employees/{id}")
    EmployeeDTO getEmployee(@PathVariable("id") Long id);

    /**
     * Récupère tous les employés d'un département
     * ENDPOINT PRINCIPAL DE LIAISON
     */
    @GetMapping("/api/employees/department/{departmentId}")
    List<EmployeeDTO> getEmployeesByDepartment(@PathVariable("departmentId") Long departmentId);
}
```

### **5. client/EmployeeClientFallback.java - Fallback**
```java
package com.rh.department_service.client;

import com.rh.department_service.dto.EmployeeDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.Collections;
import java.util.List;

/**
 * Fallback pour EmployeeClient
 * Utilisé quand Employee Service est indisponible
 */
@Component
@Slf4j
public class EmployeeClientFallback implements EmployeeClient {

    @Override
    public EmployeeDTO getEmployee(Long id) {
        log.warn("Employee Service unavailable, returning fallback for employee ID: {}", id);
        return EmployeeDTO.builder()
            .id(id)
            .firstName("Unknown")
            .lastName("Employee")
            .email("unknown@company.com")
            .build();
    }

    @Override
    public List<EmployeeDTO> getEmployeesByDepartment(Long departmentId) {
        log.warn("Employee Service unavailable, returning empty list for department: {}", departmentId);
        return Collections.emptyList();
    }
}
```

### **6. service/DepartmentService.java - Logique Métier**
```java
package com.rh.department_service.service;

import com.rh.department_service.client.EmployeeClient;
import com.rh.department_service.dto.*;
import com.rh.department_service.model.Department;
import com.rh.department_service.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion des départements
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeClient employeeClient;  // LIAISON AVEC EMPLOYEE SERVICE

    /**
     * Création d'un nouveau département
     */
    public DepartmentDTO createDepartment(CreateDepartmentRequest request) {
        log.info("Creating new department: {}", request.getName());

        // Validation unicité du code
        if (departmentRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Department code already exists: " + request.getCode());
        }

        Department department = Department.builder()
            .code(request.getCode().toUpperCase())
            .name(request.getName())
            .description(request.getDescription())
            .budget(request.getBudget())
            .managerId(request.getManagerId())
            .location(request.getLocation())
            .phone(request.getPhone())
            .email(request.getEmail())
            .status("Actif")
            .build();

        Department savedDepartment = departmentRepository.save(department);
        return convertToDTO(savedDepartment, true); // true = inclure les employés
    }

    /**
     * Récupération de tous les départements
     */
    @Transactional(readOnly = true)
    public List<DepartmentDTO> getAllDepartments() {
        List<Department> departments = departmentRepository.findAll();
        return departments.stream()
            .map(dept -> convertToDTO(dept, false)) // false = sans les employés
            .collect(Collectors.toList());
    }

    /**
     * Récupération d'un département par ID avec ses employés
     */
    @Transactional(readOnly = true)
    public DepartmentDTO getDepartmentById(Long id) {
        Department department = departmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Department not found with id: " + id));
        return convertToDTO(department, true); // true = inclure les employés
    }

    /**
     * MÉTHODE PRINCIPALE DE LIAISON
     * Récupération des employés d'un département
     */
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getDepartmentEmployees(Long departmentId) {
        log.info("Getting employees for department: {}", departmentId);

        // Vérification que le département existe
        if (!departmentRepository.existsById(departmentId)) {
            throw new RuntimeException("Department not found with id: " + departmentId);
        }

        // APPEL VERS EMPLOYEE SERVICE VIA FEIGN
        try {
            List<EmployeeDTO> employees = employeeClient.getEmployeesByDepartment(departmentId);
            log.info("Found {} employees for department {}", employees.size(), departmentId);
            return employees;
        } catch (Exception e) {
            log.error("Error calling Employee Service for department {}: {}", departmentId, e.getMessage());
            throw new RuntimeException("Unable to retrieve employees for department: " + departmentId);
        }
    }

    /**
     * Mise à jour d'un département
     */
    public DepartmentDTO updateDepartment(Long id, UpdateDepartmentRequest request) {
        Department department = departmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Department not found with id: " + id));

        // Mise à jour des champs
        if (request.getName() != null) {
            department.setName(request.getName());
        }
        if (request.getDescription() != null) {
            department.setDescription(request.getDescription());
        }
        if (request.getBudget() != null) {
            department.setBudget(request.getBudget());
        }
        if (request.getManagerId() != null) {
            department.setManagerId(request.getManagerId());
        }

        Department updatedDepartment = departmentRepository.save(department);
        return convertToDTO(updatedDepartment, true);
    }

    /**
     * Conversion Entity → DTO avec liaison Employee Service
     */
    private DepartmentDTO convertToDTO(Department department, boolean includeEmployees) {
        DepartmentDTO.DepartmentDTOBuilder builder = DepartmentDTO.builder()
            .id(department.getId())
            .code(department.getCode())
            .name(department.getName())
            .description(department.getDescription())
            .budget(department.getBudget())
            .managerId(department.getManagerId())
            .status(department.getStatus())
            .location(department.getLocation())
            .phone(department.getPhone())
            .email(department.getEmail())
            .createdAt(department.getCreatedAt())
            .updatedAt(department.getUpdatedAt());

        // LIAISON : Récupération des infos du manager
        if (department.getManagerId() != null) {
            try {
                EmployeeDTO manager = employeeClient.getEmployee(department.getManagerId());
                builder.manager(manager);
            } catch (Exception e) {
                log.warn("Could not retrieve manager info for department {}: {}", 
                    department.getId(), e.getMessage());
            }
        }

        // LIAISON : Récupération des employés si demandé
        if (includeEmployees) {
            try {
                List<EmployeeDTO> employees = employeeClient.getEmployeesByDepartment(department.getId());
                builder.employees(employees);
                builder.employeeCount(employees.size());
            } catch (Exception e) {
                log.warn("Could not retrieve employees for department {}: {}", 
                    department.getId(), e.getMessage());
                builder.employeeCount(0);
            }
        }

        return builder.build();
    }
}
```

### **7. controller/DepartmentController.java - API REST**
```java
package com.rh.department_service.controller;

import com.rh.department_service.dto.*;
import com.rh.department_service.service.DepartmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Contrôleur REST pour la gestion des départements
 */
@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DepartmentController {

    private final DepartmentService departmentService;

    /**
     * Création d'un nouveau département
     */
    @PostMapping
    public ResponseEntity<DepartmentDTO> createDepartment(@Valid @RequestBody CreateDepartmentRequest request) {
        DepartmentDTO department = departmentService.createDepartment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(department);
    }

    /**
     * Récupération de tous les départements
     */
    @GetMapping
    public ResponseEntity<List<DepartmentDTO>> getAllDepartments() {
        List<DepartmentDTO> departments = departmentService.getAllDepartments();
        return ResponseEntity.ok(departments);
    }

    /**
     * Récupération d'un département par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<DepartmentDTO> getDepartmentById(@PathVariable Long id) {
        DepartmentDTO department = departmentService.getDepartmentById(id);
        return ResponseEntity.ok(department);
    }

    /**
     * ENDPOINT PRINCIPAL DE LIAISON
     * Récupération des employés d'un département
     */
    @GetMapping("/{id}/employees")
    public ResponseEntity<List<EmployeeDTO>> getDepartmentEmployees(@PathVariable Long id) {
        List<EmployeeDTO> employees = departmentService.getDepartmentEmployees(id);
        return ResponseEntity.ok(employees);
    }

    /**
     * Mise à jour d'un département
     */
    @PutMapping("/{id}")
    public ResponseEntity<DepartmentDTO> updateDepartment(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDepartmentRequest request) {
        DepartmentDTO department = departmentService.updateDepartment(id, request);
        return ResponseEntity.ok(department);
    }

    /**
     * Suppression d'un département
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return ResponseEntity.noContent().build();
    }
}
```

---

## 🔗 LIAISON ENTRE LES DEUX MICROSERVICES

### **Comment les deux services communiquent :**

#### **1. Employee Service → Department Service**
```java
// Dans Employee, on stocke juste l'ID du département
@Column(nullable = false)
private Long departmentId;  // Référence vers Department Service
```

#### **2. Department Service → Employee Service**
```java
// Department utilise Feign Client pour récupérer les employés
@FeignClient(name = "employee-service")
public interface EmployeeClient {
    @GetMapping("/api/employees/department/{departmentId}")
    List<EmployeeDTO> getEmployeesByDepartment(@PathVariable Long departmentId);
}
```

#### **3. Flux de Communication**
```
1. Client demande : GET /api/departments/1/employees
2. Department Service reçoit la requête
3. Department Service appelle Employee Service via Feign :
   GET http://employee-service/api/employees/department/1
4. Employee Service retourne la liste des employés
5. Department Service retourne la réponse au client
```

#### **4. Configuration Eureka**
```yaml
# Les deux services s'enregistrent dans Eureka
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

#### **5. Résilience avec Fallback**
```java
// Si Employee Service est down, Department Service utilise le fallback
@Component
public class EmployeeClientFallback implements EmployeeClient {
    @Override
    public List<EmployeeDTO> getEmployeesByDepartment(Long departmentId) {
        return Collections.emptyList(); // Retourne liste vide
    }
}
```

### **Avantages de cette Architecture :**
- ✅ **Indépendance** : Chaque service a sa propre base de données
- ✅ **Scalabilité** : Services peuvent évoluer indépendamment
- ✅ **Résilience** : Fallback en cas de panne
- ✅ **Performance** : Communication via Eureka et load balancing
- ✅ **Maintenance** : Code séparé et spécialisé

Cette implémentation montre comment deux microservices peuvent collaborer tout en restant indépendants !