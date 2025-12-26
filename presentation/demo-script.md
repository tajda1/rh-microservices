# Script Détaillé - Démo Technique 10 Minutes

## 🎬 Script de Présentation

### **MINUTE 0:00-1:30 - INTRODUCTION**

**[Écran: Diagramme d'architecture]**

> "Bonjour, je vais vous présenter notre système de gestion RH basé sur une architecture microservices. 
> 
> Nous avons 6 microservices métier : Auth, Employee, Department, Payroll, Leave et Notification, plus l'infrastructure avec Eureka pour le service discovery et Gateway pour le routage.
> 
> Stack technique : Spring Boot 3.5, Angular 20, MySQL, avec JWT pour la sécurité et RabbitMQ pour le messaging."

**À montrer :**
- Diagramme d'architecture
- Structure des dossiers du projet
- Technologies utilisées

---

### **MINUTE 1:30-3:00 - INFRASTRUCTURE**

**[Écran: Terminal + Browser]**

> "Commençons par l'infrastructure. Je démarre tous les services..."

**Actions :**
1. **Eureka Server** - `http://localhost:8761`
   - Montrer le dashboard avec tous les services enregistrés
   
2. **Gateway** - Test de routage
   - `GET http://localhost:8080/api/employees` → Route vers Employee Service
   - `GET http://localhost:8080/api/departments` → Route vers Department Service

3. **Config Server**
   - Montrer `config-repo/application.yml`
   - Expliquer la configuration centralisée

**Script :**
> "Eureka affiche tous nos services enregistrés. Le Gateway route automatiquement vers les bons services. La configuration est centralisée dans le Config Server."

---

### **MINUTE 3:00-7:00 - SERVICES MÉTIER (4 minutes, ~40s par service)**

#### **3:00-3:45 - Auth Service**

**[Écran: Postman + Code]**

**Tests API :**
```bash
POST http://localhost:8085/api/auth/register
{
  "username": "demo_user",
  "email": "demo@test.com",
  "password": "password123",
  "roles": ["EMPLOYEE"]
}

POST http://localhost:8085/api/auth/login
{
  "username": "demo_user",
  "password": "password123"
}
```

**À montrer dans le code :**
- `AuthController.java` - endpoints
- `JwtUtils.java` - génération token
- `SecurityConfig.java` - configuration sécurité

**Script :**
> "Auth Service gère l'authentification avec JWT. Voici l'enregistrement d'un utilisateur et la génération du token."

#### **3:45-4:30 - Employee Service**

**[Écran: Postman + Code]**

**Tests API :**
```bash
GET http://localhost:8081/api/employees
Authorization: Bearer {jwt_token}

POST http://localhost:8081/api/employees
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@company.com",
  "salary": 50000,
  "position": "DEVELOPER",
  "departmentId": 1
}
```

**À montrer dans le code :**
- `Employee.java` - entité avec validations
- `EmployeeService.java` - logique métier
- Configuration des contraintes (salaire min/max)

**Script :**
> "Employee Service avec validation métier : salaire entre 1500 et 100000, validation email, positions prédéfinies."

#### **4:30-5:15 - Department Service**

**[Écran: Postman + Code]**

**Tests API :**
```bash
POST http://localhost:8082/api/departments
{
  "name": "IT Department",
  "description": "Information Technology",
  "managerId": 1
}

GET http://localhost:8082/api/departments/1/employees
```

**À montrer dans le code :**
- `DepartmentService.java` - communication avec Employee Service via Feign
- `EmployeeClient.java` - Feign client
- Contrainte : max 50 employés par département

**Script :**
> "Department Service communique avec Employee Service via OpenFeign pour récupérer les employés d'un département."

#### **5:15-6:00 - Payroll Service**

**[Écran: Postman + Code + Logs]**

**Tests API :**
```bash
POST http://localhost:8083/api/paie/calculate/1
# Calcul automatique avec CNSS, AMO, IR

GET http://localhost:8083/api/paie/employee/1/payslips
```

**À montrer dans le code :**
- `PayrollCalculationService.java` - calculs automatiques
- Configuration des taux (CNSS: 4.48%, AMO: 2.26%)
- `PayrollBatchConfig.java` - traitement en lot
- Circuit breaker vers Employee Service

**Script :**
> "Payroll Service calcule automatiquement les cotisations sociales et l'impôt. Spring Batch traite la paie mensuelle avec circuit breaker pour la résilience."

#### **6:00-6:45 - Leave Service**

**[Écran: Postman + Code]**

**Tests API :**
```bash
POST http://localhost:8084/api/leaves
{
  "employeeId": 1,
  "startDate": "2024-01-15",
  "endDate": "2024-01-20",
  "type": "ANNUAL",
  "reason": "Vacances"
}

PUT http://localhost:8084/api/leaves/1/approve
```

**À montrer dans le code :**
- `LeaveService.java` - workflow d'approbation
- Validation : 25 jours max par an
- Types de congés configurés

**Script :**
> "Leave Service gère les demandes de congés avec workflow d'approbation et validation des quotas annuels."

#### **6:45-7:00 - Notification Service**

**[Écran: Logs + RabbitMQ + Email]**

**À montrer :**
- RabbitMQ Management UI
- Queues configurées
- Email envoyé automatiquement
- `NotificationService.java` - templates

**Script :**
> "Notification Service utilise RabbitMQ pour le messaging asynchrone et envoie des emails automatiques lors des événements RH."

---

### **MINUTE 7:00-9:00 - FRONTEND ANGULAR**

**[Écran: Application Angular]**

**Workflow de démonstration :**

1. **Login** (20s)
   - Connexion admin
   - Dashboard avec statistiques

2. **Gestion Employés** (30s)
   - Création nouvel employé
   - Validation en temps réel
   - Liste avec pagination

3. **Workflow Congés** (40s)
   - Demande de congé (vue employé)
   - Approbation (vue manager)
   - Notification automatique

4. **Paie** (30s)
   - Génération bulletin de paie
   - Calculs automatiques affichés
   - Historique des paies

**À montrer dans le code :**
- `auth.service.ts` - gestion JWT
- `employee.service.ts` - appels API
- Guards et interceptors
- Composants Angular Material

**Script :**
> "Frontend Angular avec authentification JWT, interface Material Design, et workflow complet employé-manager avec notifications en temps réel."

---

### **MINUTE 9:00-10:00 - MONITORING & CONCLUSION**

**[Écran: Actuator + Eureka + Terminal]**

**À montrer :**
1. **Actuator Endpoints**
   - `http://localhost:8081/actuator/health`
   - `http://localhost:8083/actuator/metrics`

2. **Circuit Breaker**
   - Arrêter Employee Service
   - Montrer fallback dans Payroll Service

3. **Service Discovery**
   - Redémarrer un service
   - Auto-registration dans Eureka

**Script :**
> "Le système inclut monitoring avec Actuator, circuit breakers pour la résilience, et service discovery automatique.
> 
> Cette architecture microservices offre scalabilité, résilience et maintenabilité pour un système RH complet.
> 
> Merci pour votre attention !"

---

## 🎯 Points Clés à Retenir

1. **Architecture moderne** avec séparation claire
2. **Sécurité robuste** avec JWT
3. **Communication résiliente** avec circuit breakers
4. **Interface utilisateur moderne** avec Angular
5. **Monitoring intégré** pour la production
6. **Scalabilité** - chaque service évolue indépendamment

## 📋 Checklist Avant Démo

- [ ] Tous les services démarrés
- [ ] Base de données initialisée
- [ ] Postman collections prêtes
- [ ] Frontend compilé et accessible
- [ ] RabbitMQ démarré
- [ ] Données de test créées