# Diagramme de Classes - Base de Données Microservices RH

## 🗄️ Architecture Database per Service

Chaque microservice possède sa propre base de données pour assurer l'isolation et l'indépendance.

---

## 📊 Diagramme de Classes UML

```mermaid
classDiagram
    %% AUTH SERVICE DATABASE (auth_db)
    class UserAccount {
        +Long id PK
        +String username UK
        +String email UK
        +String password
        +String firstName
        +String lastName
        +Long employeeId FK
        +Boolean enabled
        +LocalDateTime createdAt
        +LocalDateTime updatedAt
        +LocalDateTime lastLogin
        +Set~Role~ roles
        --
        +register() UserAccount
        +login(credentials) JwtResponse
        +changePassword(oldPwd, newPwd) boolean
        +updateProfile(profileData) UserAccount
        +resetPassword(email) boolean
        +validateToken(token) boolean
        +getUserStatistics() UserStatisticsDTO
        +enableAccount() void
        +disableAccount() void
        +updateLastLogin() void
        +hasRole(roleName) boolean
        +addRole(role) void
        +removeRole(role) void
    }

    class Role {
        +Long id PK
        +RoleName name UK
        +String description
        --
        +createRole(name, description) Role
        +updateDescription(description) void
        +getPermissions() List~String~
        +isAdminRole() boolean
        +isEmployeeRole() boolean
    }

    class UserRoles {
        +Long userId FK
        +Long roleId FK
        --
        +assignRole(userId, roleId) void
        +removeRole(userId, roleId) void
        +getUserRoles(userId) List~Role~
        +getRoleUsers(roleId) List~UserAccount~
    }

    %% EMPLOYEE SERVICE DATABASE (employee_db)
    class Employee {
        +Long id PK
        +String matricule UK
        +String firstName
        +String lastName
        +String imageUrl
        +String email UK
        +String phone
        +LocalDate dateNaissance
        +String role
        +String statut
        +Double salary
        +LocalDate hireDate
        +Long departmentId FK
        +LocalDate createdAt
        +LocalDate updatedAt
        --
        +createEmployee(employeeData) Employee
        +updateEmployee(id, employeeData) Employee
        +deleteEmployee(id) boolean
        +getEmployeeById(id) Employee
        +getAllEmployees(pageable) Page~Employee~
        +searchEmployees(criteria) List~Employee~
        +getEmployeesByDepartment(deptId) List~Employee~
        +updateSalary(id, newSalary) Employee
        +changeStatus(id, status) Employee
        +generateMatricule() String
        +validateSalaryRange(salary) boolean
        +calculateAge() Integer
        +calculateSeniority() Integer
        +isActive() boolean
        +promoteEmployee(id, newRole) Employee
        +transferToDepartment(id, deptId) Employee
        +getEmployeeHistory(id) List~EmployeeHistory~
        +uploadPhoto(id, imageFile) String
        +exportEmployeeData() List~EmployeeDTO~
    }

    %% DEPARTMENT SERVICE DATABASE (department_db)
    class Department {
        +Long id PK
        +String code UK
        +String name
        +String description
        +Double budget
        +Long managerId FK
        +String status
        +String location
        +String phone
        +String email
        +LocalDateTime createdAt
        +LocalDateTime updatedAt
        +Integer employeeCount
        --
        +createDepartment(deptData) Department
        +updateDepartment(id, deptData) Department
        +deleteDepartment(id) boolean
        +getDepartmentById(id) Department
        +getAllDepartments() List~Department~
        +getDepartmentEmployees(id) List~EmployeeDTO~
        +assignManager(deptId, managerId) Department
        +updateBudget(id, budget) Department
        +activateDepartment(id) Department
        +deactivateDepartment(id) Department
        +generateDepartmentCode() String
        +validateMaxEmployees() boolean
        +calculateBudgetUtilization() Double
        +getDepartmentStatistics(id) DepartmentStatsDTO
        +transferEmployees(fromDept, toDept) boolean
        +getManagerInfo(id) EmployeeDTO
        +getDepartmentHierarchy() List~DepartmentDTO~
        +searchDepartments(criteria) List~Department~
        +exportDepartmentReport() DepartmentReportDTO
    }

    %% PAYROLL SERVICE DATABASE (payroll_db)
    class FichePaie {
        +Long id PK
        +Long employeId FK
        +Integer mois
        +Integer annee
        +BigDecimal salaireBase
        +BigDecimal primes
        +BigDecimal deductions
        +BigDecimal salaireBrut
        +BigDecimal salaireNet
        +LocalDate datePaiement
        +StatutPaie statut
        +BigDecimal cotisationCNSS
        +BigDecimal cotisationAMO
        +BigDecimal impotRevenu
        +Integer joursAbsence
        +Integer joursCongeNonPaye
        +List~ElementPaie~ elements
        --
        +calculatePayroll(employeeId, month, year) FichePaie
        +generatePayslip(employeeId, month, year) PayslipDTO
        +validatePayroll(id) FichePaie
        +processPayment(id) FichePaie
        +cancelPayroll(id) FichePaie
        +calculateGrossSalary() BigDecimal
        +calculateNetSalary() BigDecimal
        +calculateCNSS(salaire) BigDecimal
        +calculateAMO(salaire) BigDecimal
        +calculateIR(salaire) BigDecimal
        +applyAbsenceDeductions(jours) BigDecimal
        +addBonus(montant, libelle) void
        +addDeduction(montant, libelle) void
        +getPayrollHistory(employeeId) List~FichePaie~
        +exportPayslipPDF(id) byte[]
        +sendPayslipEmail(id) boolean
        +getMonthlyPayrollSummary(month, year) PayrollSummaryDTO
        +processMonthlyBatch(month, year) BatchResultDTO
    }

    class ElementPaie {
        +Long id PK
        +Long fichePaieId FK
        +TypeElement type
        +String libelle
        +BigDecimal montant
        +String description
        --
        +addElement(fichePaie, type, libelle, montant) ElementPaie
        +updateMontant(newMontant) void
        +deleteElement() boolean
        +calculateTotalByType(type) BigDecimal
        +getElementsByFiche(ficheId) List~ElementPaie~
        +validateMontant() boolean
    }

    class ElementVariable {
        +Long id PK
        +Long employeId FK
        +Integer mois
        +Integer annee
        +TypeVariable type
        +String libelle
        +BigDecimal montant
        --
        +addVariableElement(employeeId, month, year, type, libelle, montant) ElementVariable
        +updateElement(id, newMontant) ElementVariable
        +deleteElement(id) boolean
        +getEmployeeVariables(employeeId, month, year) List~ElementVariable~
        +calculateTotalPrimes(employeeId, month, year) BigDecimal
        +calculateTotalRetenues(employeeId, month, year) BigDecimal
        +validateElement() boolean
        +getVariableHistory(employeeId) List~ElementVariable~
    }

    %% LEAVE SERVICE DATABASE (leave_db)
    class LeaveRequest {
        +Long id PK
        +Long employeeId FK
        +String employeeName
        +LeaveType leaveType
        +LocalDate startDate
        +LocalDate endDate
        +Integer duration
        +String reason
        +LeaveStatus status
        +String hrComment
        +LocalDateTime createdAt
        +LocalDateTime updatedAt
        +LocalDateTime approvedAt
        +String createdBy
        +String modifiedBy
        --
        +createLeaveRequest(requestData) LeaveRequest
        +updateLeaveRequest(id, requestData) LeaveRequest
        +deleteLeaveRequest(id) boolean
        +approveLeave(id, comment) LeaveRequest
        +rejectLeave(id, comment) LeaveRequest
        +cancelLeave(id) LeaveRequest
        +getLeaveById(id) LeaveRequest
        +getEmployeeLeaves(employeeId) List~LeaveRequest~
        +getPendingLeaves() List~LeaveRequest~
        +getLeavesByStatus(status) List~LeaveRequest~
        +calculateDuration(startDate, endDate) Integer
        +validateLeaveRequest(request) boolean
        +checkOverlappingLeaves(employeeId, startDate, endDate) boolean
        +getLeaveHistory(employeeId, year) List~LeaveRequest~
        +exportLeaveReport(criteria) LeaveReportDTO
        +sendLeaveNotification(id, type) boolean
        +getLeaveCalendar(month, year) List~LeaveCalendarDTO~
        +bulkApproveLeaves(leaveIds) List~LeaveRequest~
    }

    class LeaveBalance {
        +Long id PK
        +Long employeeId FK
        +Integer year
        +Integer allocatedDays
        +Integer usedDays
        +Integer remainingDays
        +Integer congesPayesUsed
        +Integer congeMaladieUsed
        +Integer congeMaterniteUsed
        +Integer congePaterniteUsed
        +Integer congePersonnelUsed
        +Integer formationUsed
        +LocalDateTime createdAt
        +LocalDateTime updatedAt
        --
        +initializeBalance(employeeId, year) LeaveBalance
        +updateBalance(employeeId, year, usedDays) LeaveBalance
        +resetBalance(employeeId, year) LeaveBalance
        +getEmployeeBalance(employeeId, year) LeaveBalance
        +calculateRemainingDays() Integer
        +addUsedDays(days, type) void
        +subtractUsedDays(days, type) void
        +validateSufficientBalance(days, type) boolean
        +getBalanceByType(type) Integer
        +transferUnusedDays(fromYear, toYear) boolean
        +getBalanceHistory(employeeId) List~LeaveBalance~
        +generateBalanceReport(year) BalanceReportDTO
        +bulkUpdateBalances(year, allocatedDays) List~LeaveBalance~
        +getExpiringBalances(year) List~LeaveBalance~
    }

    %% NOTIFICATION SERVICE DATABASE (notification_db)
    class Notification {
        +Long id PK
        +Long userId FK
        +String recipientEmail
        +String subject
        +String message
        +NotificationType type
        +NotificationStatus status
        +LocalDateTime sentAt
        +LocalDateTime readAt
        +String source
        +Map~String,Object~ metadata
        +LocalDateTime createdAt
        --
        +sendNotification(notificationData) Notification
        +sendEmail(recipient, subject, message) Notification
        +sendSMS(phoneNumber, message) Notification
        +sendPushNotification(userId, message) Notification
        +markAsRead(id) Notification
        +markAsDelivered(id) Notification
        +markAsFailed(id, reason) Notification
        +getUserNotifications(userId) List~Notification~
        +getUnreadNotifications(userId) List~Notification~
        +deleteNotification(id) boolean
        +bulkMarkAsRead(userId) Integer
        +resendFailedNotification(id) Notification
        +scheduleNotification(notificationData, sendAt) Notification
        +cancelScheduledNotification(id) boolean
        +getNotificationHistory(userId, days) List~Notification~
        +generateNotificationReport(criteria) NotificationReportDTO
        +processEmailQueue() Integer
        +processSMSQueue() Integer
        +cleanupOldNotifications(days) Integer
        +getNotificationStatistics() NotificationStatsDTO
        +validateRecipient(email) boolean
        +createTemplate(name, content) NotificationTemplate
    }

    %% Relations Intra-Service
    UserAccount ||--o{ UserRoles : "user_roles"
    Role ||--o{ UserRoles : "user_roles"
    
    FichePaie ||--o{ ElementPaie : "fiche_paie_id"
    
    %% Relations Inter-Services (Références logiques)
    UserAccount }o--|| Employee : "employeeId (cross-service)"
    Employee }o--|| Department : "departmentId (cross-service)"
    Department }o--|| Employee : "managerId (cross-service)"
    
    FichePaie }o--|| Employee : "employeId (cross-service)"
    ElementVariable }o--|| Employee : "employeId (cross-service)"
    
    LeaveRequest }o--|| Employee : "employeeId (cross-service)"
    LeaveBalance }o--|| Employee : "employeeId (cross-service)"
    
    Notification }o--|| UserAccount : "userId (cross-service)"

    %% Enums
    class RoleName {
        <<enumeration>>
        ROLE_RH
        ROLE_EMPLOYEE
    }

    class StatutPaie {
        <<enumeration>>
        EN_ATTENTE
        VALIDEE
        PAYEE
        ANNULEE
    }

    class TypeElement {
        <<enumeration>>
        PRIME
        INDEMNITE
        RETENUE
        AVANTAGE
    }

    class TypeVariable {
        <<enumeration>>
        PRIME
        RETENUE
    }

    class LeaveType {
        <<enumeration>>
        ANNUAL
        SICK
        MATERNITY
        PATERNITY
        UNPAID
    }

    class LeaveStatus {
        <<enumeration>>
        EN_ATTENTE
        APPROUVE
        REJETE
        ANNULE
    }

    class NotificationType {
        <<enumeration>>
        EMAIL
        SMS
        PUSH
        SYSTEM
    }

    class NotificationStatus {
        <<enumeration>>
        PENDING
        SENT
        DELIVERED
        FAILED
        READ
    }
```

---

## 🎯 Fonctionnalités Métier par Service

### **Auth Service - Gestion des Utilisateurs et Sécurité**
- **Authentification** : Login/logout, validation JWT
- **Autorisation** : Gestion des rôles et permissions
- **Gestion des comptes** : Création, modification, activation/désactivation
- **Sécurité** : Changement de mot de passe, reset password
- **Audit** : Suivi des connexions et activités

### **Employee Service - Gestion des Employés**
- **CRUD Employés** : Création, lecture, mise à jour, suppression
- **Recherche avancée** : Par nom, département, poste, salaire
- **Gestion des données** : Matricule auto-généré, validation métier
- **Historique** : Suivi des modifications et promotions
- **Export/Import** : Données employés en différents formats
- **Photos** : Upload et gestion des photos de profil

### **Department Service - Gestion Organisationnelle**
- **Structure organisationnelle** : Création et gestion des départements
- **Gestion budgétaire** : Allocation et suivi des budgets
- **Management** : Attribution des managers et hiérarchie
- **Statistiques** : Rapports sur les effectifs et budgets
- **Communication inter-services** : Récupération des employés via Feign

### **Payroll Service - Gestion de la Paie**
- **Calculs automatiques** : Salaire brut/net, cotisations sociales
- **Éléments variables** : Primes, retenues, indemnités
- **Traitement en lot** : Paie mensuelle via Spring Batch
- **Conformité légale** : CNSS (4.48%), AMO (2.26%), IR selon barème
- **Bulletins de paie** : Génération PDF et envoi email
- **Historique** : Suivi des paies et statistiques

### **Leave Service - Gestion des Congés**
- **Demandes de congés** : Création, validation, approbation
- **Soldes de congés** : Calcul automatique, report d'une année
- **Workflow d'approbation** : Circuit de validation hiérarchique
- **Types de congés** : Payés, maladie, maternité, formation
- **Calendrier** : Vue globale des absences
- **Rapports** : Statistiques et exports

### **Notification Service - Communication**
- **Multi-canal** : Email, SMS, push notifications
- **Templates** : Modèles prédéfinis pour différents événements
- **Queue management** : Traitement asynchrone via RabbitMQ
- **Suivi** : Statuts de livraison et accusés de réception
- **Planification** : Notifications programmées
- **Nettoyage automatique** : Purge des anciennes notifications

---

## 🔗 Relations et Cardinalités

### **Relations Intra-Service (Même Base de Données)**

#### **Auth Service (auth_db)**
```
UserAccount (1) ←→ (*) UserRoles (*) ←→ (1) Role
- Un utilisateur peut avoir plusieurs rôles
- Un rôle peut être assigné à plusieurs utilisateurs
- Table de liaison : user_roles
```

#### **Payroll Service (payroll_db)**
```
FichePaie (1) ←→ (*) ElementPaie
- Une fiche de paie contient plusieurs éléments (primes, retenues)
- Cascade ALL : suppression fiche → suppression éléments
```

### **Relations Inter-Services (Cross-Database)**

#### **Employee ↔ Department**
```
Employee (*) ←→ (1) Department
- Plusieurs employés appartiennent à un département
- Référence : Employee.departmentId → Department.id
- Communication via Feign Client
```

#### **Department ↔ Employee (Manager)**
```
Department (1) ←→ (0..1) Employee
- Un département peut avoir un manager (employé)
- Référence : Department.managerId → Employee.id
- Communication via Feign Client
```

#### **UserAccount ↔ Employee**
```
UserAccount (1) ←→ (0..1) Employee
- Un compte utilisateur peut être lié à un employé
- Référence : UserAccount.employeeId → Employee.id
- Communication via Feign Client
```

#### **Employee ↔ Payroll**
```
Employee (1) ←→ (*) FichePaie
Employee (1) ←→ (*) ElementVariable
- Un employé a plusieurs fiches de paie
- Un employé peut avoir des éléments variables
- Référence : FichePaie.employeId → Employee.id
```

#### **Employee ↔ Leave**
```
Employee (1) ←→ (*) LeaveRequest
Employee (1) ←→ (*) LeaveBalance
- Un employé peut faire plusieurs demandes de congé
- Un employé a un solde de congés par année
- Référence : LeaveRequest.employeeId → Employee.id
```

#### **UserAccount ↔ Notification**
```
UserAccount (1) ←→ (*) Notification
- Un utilisateur peut recevoir plusieurs notifications
- Référence : Notification.userId → UserAccount.id
```

---

## 📋 Contraintes et Index

### **Contraintes d'Unicité**
```sql
-- Auth Service
ALTER TABLE user_accounts ADD CONSTRAINT uk_username UNIQUE (username);
ALTER TABLE user_accounts ADD CONSTRAINT uk_email UNIQUE (email);
ALTER TABLE roles ADD CONSTRAINT uk_role_name UNIQUE (name);

-- Employee Service  
ALTER TABLE employees ADD CONSTRAINT uk_matricule UNIQUE (matricule);
ALTER TABLE employees ADD CONSTRAINT uk_employee_email UNIQUE (email);

-- Department Service
ALTER TABLE departments ADD CONSTRAINT uk_department_code UNIQUE (code);

-- Leave Service
ALTER TABLE leave_balances ADD CONSTRAINT uk_employee_year UNIQUE (employee_id, year);
```

### **Index de Performance**
```sql
-- Index sur les clés étrangères cross-service
CREATE INDEX idx_employee_department_id ON employees(department_id);
CREATE INDEX idx_fiche_paie_employe_id ON fiche_paie(employe_id);
CREATE INDEX idx_leave_request_employee_id ON leave_requests(employee_id);
CREATE INDEX idx_notification_user_id ON notifications(user_id);

-- Index sur les dates fréquemment utilisées
CREATE INDEX idx_fiche_paie_mois_annee ON fiche_paie(mois, annee);
CREATE INDEX idx_leave_request_dates ON leave_requests(start_date, end_date);
CREATE INDEX idx_leave_balance_year ON leave_balances(year);
```

---

## 🔄 Communication Inter-Services

### **Feign Clients pour Relations Cross-Database**

```java
// Dans Department Service
@FeignClient(name = "employee-service")
public interface EmployeeClient {
    @GetMapping("/api/employees/{id}")
    EmployeeDTO getEmployee(@PathVariable Long id);
    
    @GetMapping("/api/employees/department/{departmentId}")
    List<EmployeeDTO> getEmployeesByDepartment(@PathVariable Long departmentId);
}

// Dans Payroll Service
@FeignClient(name = "employee-service")
public interface EmployeeClient {
    @GetMapping("/api/employees/{id}")
    EmployeeDTO getEmployee(@PathVariable Long id);
}

@FeignClient(name = "leave-service")
public interface LeaveClient {
    @GetMapping("/api/leaves/employee/{employeeId}/absences")
    List<LeaveDTO> getEmployeeAbsences(@PathVariable Long employeeId, 
                                      @RequestParam int month, 
                                      @RequestParam int year);
}
```

---

## 🎯 Avantages de cette Architecture

### **Isolation des Données**
- ✅ Chaque service gère ses propres données
- ✅ Pas de dépendances directes entre bases
- ✅ Évolutivité indépendante des schémas

### **Scalabilité**
- ✅ Chaque DB peut être optimisée pour son usage
- ✅ Scaling horizontal par service
- ✅ Technologies de DB différentes possibles

### **Résilience**
- ✅ Panne d'une DB n'affecte qu'un service
- ✅ Circuit breakers pour les appels cross-service
- ✅ Fallback strategies implémentées

### **Sécurité**
- ✅ Accès aux données contrôlé par service
- ✅ Pas d'accès direct cross-database
- ✅ Authentification/autorisation par API

---

## ⚠️ Défis et Solutions

### **Cohérence des Données**
```
Défi : Maintenir la cohérence entre services
Solution : 
- Event-driven architecture avec RabbitMQ
- Saga pattern pour transactions distribuées
- Eventual consistency acceptée
```

### **Requêtes Cross-Service**
```
Défi : Jointures entre services impossibles
Solution :
- Feign clients pour récupération de données
- Cache local pour données fréquentes
- Dénormalisation contrôlée
```

### **Performance**
```
Défi : Latence des appels inter-services
Solution :
- Cache Redis pour données partagées
- Async processing avec RabbitMQ
- Circuit breakers et timeouts
```

Cette architecture respecte les principes des microservices tout en maintenant la cohérence métier nécessaire au système RH.
-
--

## 🔄 Workflows Métier Principaux

### **1. Workflow Nouvel Employé**
```
1. UserAccount.register() → Création compte utilisateur
2. Employee.createEmployee() → Création fiche employé
3. Department.assignEmployee() → Attribution département
4. LeaveBalance.initializeBalance() → Initialisation solde congés
5. Notification.sendWelcomeEmail() → Email de bienvenue
```

### **2. Workflow Demande de Congé**
```
1. LeaveRequest.createLeaveRequest() → Demande employé
2. LeaveBalance.validateSufficientBalance() → Vérification solde
3. LeaveRequest.approveLeave() → Approbation manager
4. LeaveBalance.updateBalance() → Mise à jour solde
5. Notification.sendApprovalEmail() → Notification employé
```

### **3. Workflow Calcul de Paie**
```
1. FichePaie.calculatePayroll() → Calcul automatique
2. LeaveRequest.getEmployeeAbsences() → Récupération absences
3. ElementVariable.getEmployeeVariables() → Éléments variables
4. FichePaie.generatePayslip() → Génération bulletin
5. Notification.sendPayslipEmail() → Envoi par email
```

### **4. Workflow Gestion Département**
```
1. Department.createDepartment() → Création département
2. Department.assignManager() → Attribution manager
3. Employee.transferToDepartment() → Transfert employés
4. Department.updateBudget() → Gestion budget
5. Department.getDepartmentStatistics() → Rapports
```

---

## 📊 Métriques et KPIs par Service

### **Auth Service**
- Nombre d'utilisateurs actifs
- Tentatives de connexion échouées
- Temps de réponse authentification
- Répartition par rôles

### **Employee Service**
- Effectif total et par département
- Turnover et ancienneté moyenne
- Répartition salariale
- Évolution des effectifs

### **Payroll Service**
- Masse salariale totale
- Coûts sociaux (CNSS, AMO)
- Montant IR collecté
- Évolution des salaires

### **Leave Service**
- Taux d'absentéisme
- Soldes de congés moyens
- Demandes en attente
- Répartition par type de congé

### **Notification Service**
- Taux de livraison emails/SMS
- Temps de traitement des queues
- Notifications non lues
- Performance par canal

Cette architecture complète offre une gestion RH moderne avec toutes les fonctionnalités métier nécessaires, tout en respectant les principes des microservices.