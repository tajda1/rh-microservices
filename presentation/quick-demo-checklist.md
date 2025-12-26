# Checklist Démo Rapide - 10 Minutes

## ✅ Préparation Avant Démo

### **Infrastructure**
- [ ] MySQL démarré et bases créées
- [ ] RabbitMQ démarré (port 5672)
- [ ] Eureka Server démarré (port 8761)
- [ ] Config Server démarré
- [ ] Gateway Service démarré (port 8080)

### **Services Métier**
- [ ] Auth Service démarré (port 8085)
- [ ] Employee Service démarré (port 8081)
- [ ] Department Service démarré (port 8082)
- [ ] Payroll Service démarré (port 8083)
- [ ] Leave Service démarré (port 8084)
- [ ] Notification Service démarré (port 8085)

### **Frontend**
- [ ] Angular app compilée et démarrée (port 4200)
- [ ] Données de test créées

### **Outils**
- [ ] Postman avec collections prêtes
- [ ] Browser avec onglets ouverts
- [ ] Terminal avec commandes prêtes

---

## 🎬 Script Ultra-Condensé

### **0:00-1:00 - Setup & Architecture**
**Montrer rapidement :**
- Eureka Dashboard avec tous les services
- Architecture diagram
- "6 microservices + infrastructure Spring Cloud"

### **1:00-2:30 - Auth & Security**
**Actions :**
```bash
# Postman - Register
POST localhost:8085/api/auth/register
{
  "username": "demo",
  "email": "demo@test.com", 
  "password": "password123",
  "roles": ["ADMIN"]
}

# Login et récupérer JWT
POST localhost:8085/api/auth/login
```
**Dire :** "JWT sécurise tous les services"

### **2:30-4:00 - Employee Service**
**Actions :**
```bash
# Créer employé
POST localhost:8081/api/employees
Authorization: Bearer {token}
{
  "firstName": "Jean",
  "lastName": "Dupont",
  "email": "jean@company.com",
  "salary": 45000,
  "position": "DEVELOPER"
}

# Lister employés
GET localhost:8081/api/employees
```
**Dire :** "Validation métier automatique, salaire entre 1500-100000"

### **4:00-5:00 - Department & Communication**
**Actions :**
```bash
# Créer département
POST localhost:8082/api/departments
{
  "name": "IT",
  "description": "Tech team"
}

# Voir employés du département (Feign call)
GET localhost:8082/api/departments/1/employees
```
**Dire :** "Communication inter-services via OpenFeign"

### **5:00-6:00 - Payroll Calculations**
**Actions :**
```bash
# Calculer paie
POST localhost:8083/api/paie/calculate/1
{
  "month": 1,
  "year": 2024
}
```
**Montrer :** Calculs automatiques CNSS, AMO, IR
**Dire :** "Spring Batch pour traitement mensuel"

### **6:00-7:00 - Leave Management**
**Actions :**
```bash
# Demande congé
POST localhost:8084/api/leaves
{
  "employeeId": 1,
  "startDate": "2024-02-15",
  "endDate": "2024-02-20",
  "type": "ANNUAL"
}

# Approuver
PUT localhost:8084/api/leaves/1/approve
```
**Dire :** "Workflow d'approbation avec quotas"

### **7:00-8:30 - Frontend Demo**
**Montrer rapidement :**
- Login Angular
- Dashboard avec stats
- Création employé (validation temps réel)
- Workflow congé complet
- Bulletin de paie généré

### **8:30-9:30 - Notifications & Messaging**
**Montrer :**
- RabbitMQ Management UI
- Email envoyé automatiquement
- Logs de notification
**Dire :** "RabbitMQ pour messaging asynchrone"

### **9:30-10:00 - Monitoring & Resilience**
**Actions rapides :**
```bash
# Health checks
GET localhost:8081/actuator/health
GET localhost:8083/actuator/metrics

# Circuit breaker demo
# Arrêter Employee Service
# Tester Payroll → Fallback
```
**Dire :** "Actuator monitoring, circuit breakers pour résilience"

---

## 🚀 Commandes Rapides

### **Démarrage Services (Terminal)**
```bash
# Dans des terminaux séparés
cd eureka-server && mvn spring-boot:run
cd config-server && mvn spring-boot:run  
cd gateway-service && mvn spring-boot:run
cd auth-service && mvn spring-boot:run
cd employee-service && mvn spring-boot:run
cd department-service && mvn spring-boot:run
cd payroll-service && mvn spring-boot:run
cd leave-service && mvn spring-boot:run
cd notification-service && mvn spring-boot:run

# Frontend
cd frontend-rh && ng serve
```

### **URLs Importantes**
- Eureka: http://localhost:8761
- Gateway: http://localhost:8080
- Frontend: http://localhost:4200
- RabbitMQ: http://localhost:15672

### **Postman Collections**
Préparer collections avec :
- Auth endpoints (register/login)
- CRUD pour chaque service
- Headers Authorization pré-configurés

---

## 💡 Messages Clés à Transmettre

1. **"Architecture microservices moderne avec Spring Cloud"**
2. **"Sécurité JWT centralisée"**
3. **"Communication résiliente avec circuit breakers"**
4. **"Interface Angular Material moderne"**
5. **"Calculs métier automatisés"**
6. **"Messaging asynchrone RabbitMQ"**
7. **"Monitoring intégré pour production"**
8. **"Scalabilité et maintenabilité"**

---

## 🎯 Backup Plans

### **Si problème technique :**
- Screenshots/vidéos pré-enregistrées
- Postman collections exportées
- Logs d'exemple préparés

### **Si manque de temps :**
- Focus sur 3 services principaux : Auth, Employee, Payroll
- Montrer seulement frontend final
- Expliquer architecture sans démo complète

### **Questions fréquentes :**
- **"Pourquoi microservices ?"** → Scalabilité, équipes indépendantes
- **"Performance ?"** → Circuit breakers, cache, load balancing
- **"Sécurité ?"** → JWT, HTTPS, validation à tous niveaux
- **"Déploiement ?"** → Docker, Kubernetes ready