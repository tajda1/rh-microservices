# Scénarios de Test pour la Démo

## 🧪 Tests API Prêts à Exécuter

### **Auth Service Tests**

#### 1. Register User
```http
POST http://localhost:8085/api/auth/register
Content-Type: application/json

{
  "username": "demo_admin",
  "email": "admin@rh-system.com",
  "password": "Admin123!",
  "roles": ["ADMIN", "HR"]
}
```

#### 2. Login
```http
POST http://localhost:8085/api/auth/login
Content-Type: application/json

{
  "username": "demo_admin",
  "password": "Admin123!"
}
```

#### 3. Get User Profile
```http
GET http://localhost:8085/api/auth/profile
Authorization: Bearer {{jwt_token}}
```

---

### **Employee Service Tests**

#### 1. Create Employee
```http
POST http://localhost:8081/api/employees
Authorization: Bearer {{jwt_token}}
Content-Type: application/json

{
  "firstName": "Jean",
  "lastName": "Dupont",
  "email": "jean.dupont@company.com",
  "phone": "0612345678",
  "salary": 45000,
  "position": "DEVELOPER",
  "departmentId": 1,
  "hireDate": "2024-01-15"
}
```

#### 2. Get All Employees
```http
GET http://localhost:8081/api/employees?page=0&size=10
Authorization: Bearer {{jwt_token}}
```

#### 3. Update Employee
```http
PUT http://localhost:8081/api/employees/1
Authorization: Bearer {{jwt_token}}
Content-Type: application/json

{
  "firstName": "Jean",
  "lastName": "Dupont",
  "email": "jean.dupont@company.com",
  "phone": "0612345678",
  "salary": 50000,
  "position": "SENIOR_DEVELOPER",
  "departmentId": 1
}
```

#### 4. Search Employees
```http
GET http://localhost:8081/api/employees/search?keyword=Jean&position=DEVELOPER
Authorization: Bearer {{jwt_token}}
```

---

### **Department Service Tests**

#### 1. Create Department
```http
POST http://localhost:8082/api/departments
Authorization: Bearer {{jwt_token}}
Content-Type: application/json

{
  "name": "Développement",
  "description": "Équipe de développement logiciel",
  "managerId": 1,
  "budget": 500000
}
```

#### 2. Get Department with Employees
```http
GET http://localhost:8082/api/departments/1/employees
Authorization: Bearer {{jwt_token}}
```

#### 3. Update Department
```http
PUT http://localhost:8082/api/departments/1
Authorization: Bearer {{jwt_token}}
Content-Type: application/json

{
  "name": "Développement & Innovation",
  "description": "Équipe de développement et innovation",
  "managerId": 1,
  "budget": 600000
}
```

---

### **Payroll Service Tests**

#### 1. Calculate Payroll for Employee
```http
POST http://localhost:8083/api/paie/calculate/1
Authorization: Bearer {{jwt_token}}
Content-Type: application/json

{
  "month": 1,
  "year": 2024,
  "bonuses": 1000,
  "deductions": 0
}
```

#### 2. Get Employee Payslips
```http
GET http://localhost:8083/api/paie/employee/1/payslips?year=2024
Authorization: Bearer {{jwt_token}}
```

#### 3. Generate Monthly Payroll (Batch)
```http
POST http://localhost:8083/api/paie/batch/monthly
Authorization: Bearer {{jwt_token}}
Content-Type: application/json

{
  "month": 1,
  "year": 2024
}
```

#### 4. Get Payroll Statistics
```http
GET http://localhost:8083/api/paie/statistics?year=2024
Authorization: Bearer {{jwt_token}}
```

---

### **Leave Service Tests**

#### 1. Create Leave Request
```http
POST http://localhost:8084/api/leaves
Authorization: Bearer {{jwt_token}}
Content-Type: application/json

{
  "employeeId": 1,
  "startDate": "2024-02-15",
  "endDate": "2024-02-20",
  "type": "ANNUAL",
  "reason": "Vacances d'hiver"
}
```

#### 2. Approve Leave
```http
PUT http://localhost:8084/api/leaves/1/approve
Authorization: Bearer {{jwt_token}}
Content-Type: application/json

{
  "approverComment": "Approuvé - période calme"
}
```

#### 3. Get Employee Leave Balance
```http
GET http://localhost:8084/api/leaves/employee/1/balance?year=2024
Authorization: Bearer {{jwt_token}}
```

#### 4. Get Pending Leaves (Manager View)
```http
GET http://localhost:8084/api/leaves/pending
Authorization: Bearer {{jwt_token}}
```

---

### **Notification Service Tests**

#### 1. Send Manual Notification
```http
POST http://localhost:8085/api/notifications/send
Authorization: Bearer {{jwt_token}}
Content-Type: application/json

{
  "recipientEmail": "jean.dupont@company.com",
  "subject": "Test Notification",
  "message": "Ceci est un test de notification",
  "type": "INFO"
}
```

#### 2. Get User Notifications
```http
GET http://localhost:8085/api/notifications/user/1?page=0&size=10
Authorization: Bearer {{jwt_token}}
```

#### 3. Mark Notification as Read
```http
PUT http://localhost:8085/api/notifications/1/read
Authorization: Bearer {{jwt_token}}
```

---

## 🔄 Tests d'Intégration

### **Workflow Complet : Nouvel Employé**

1. **Créer utilisateur** (Auth Service)
2. **Créer employé** (Employee Service)
3. **Assigner au département** (Department Service)
4. **Calculer première paie** (Payroll Service)
5. **Vérifier notification** (Notification Service)

### **Workflow Congés**

1. **Demande congé** (Leave Service)
2. **Notification manager** (Notification Service)
3. **Approbation** (Leave Service)
4. **Impact sur paie** (Payroll Service)
5. **Notification employé** (Notification Service)

---

## 🛠️ Tests de Résilience

### **Circuit Breaker Test**

1. Arrêter Employee Service
2. Tester Payroll Service → Doit utiliser le fallback
3. Redémarrer Employee Service
4. Vérifier la récupération automatique

### **Service Discovery Test**

1. Arrêter un service
2. Vérifier disparition dans Eureka
3. Redémarrer le service
4. Vérifier réenregistrement automatique

---

## 📊 Monitoring Tests

### **Actuator Endpoints à Montrer**

```http
# Health Check
GET http://localhost:8081/actuator/health

# Metrics
GET http://localhost:8081/actuator/metrics

# Info
GET http://localhost:8081/actuator/info

# Circuit Breakers (Payroll Service)
GET http://localhost:8083/actuator/circuitbreakers
```

### **Eureka Dashboard**
- URL: `http://localhost:8761`
- Montrer tous les services enregistrés
- Status de chaque instance

---

## 🎯 Points de Démonstration Clés

1. **Validation Métier** - Tester limites salaire, email format
2. **Communication Inter-Services** - Department → Employee via Feign
3. **Sécurité** - JWT sur tous les endpoints
4. **Calculs Automatiques** - Paie avec cotisations
5. **Messaging Asynchrone** - Notifications via RabbitMQ
6. **Résilience** - Circuit breakers en action
7. **Monitoring** - Actuator endpoints
8. **Interface Utilisateur** - Angular avec Material Design