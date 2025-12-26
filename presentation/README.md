# Vidéo Démo Technique - Microservices RH (10 minutes)

## 🎥 Script de Démo Technique Condensée

### ⏱️ Timeline (10 minutes total)

#### **0:00-1:30 - Introduction Rapide**
- Architecture microservices (diagramme)
- Stack: Spring Boot + Angular + MySQL
- 6 microservices + Gateway + Eureka

#### **1:30-3:00 - Infrastructure en Action**
- Démarrage des services (Eureka Dashboard)
- Gateway routing (Postman/Browser)
- Config Server (propriétés centralisées)

#### **3:00-7:00 - Tests des Services Métier**
**Auth Service (45s):**
- Login/Register API
- JWT token generation

**Employee Service (45s):**
- CRUD employés via API
- Validation métier (salaire, email)

**Department Service (45s):**
- Création département
- Communication avec Employee Service

**Payroll Service (45s):**
- Calcul automatique paie
- Batch processing demo

**Leave Service (45s):**
- Demande congé
- Workflow d'approbation

**Notification Service (45s):**
- Email automatique
- RabbitMQ messaging

#### **7:00-9:00 - Frontend Angular**
- Interface utilisateur complète
- Workflow end-to-end: Employé → Congé → Paie
- Dashboard admin vs employé

#### **9:00-10:00 - Monitoring & Conclusion**
- Actuator endpoints
- Circuit breaker en action
- Avantages de l'architecture