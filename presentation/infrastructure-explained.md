# Infrastructure Microservices - Rôles et Objectifs

## 🏗️ Vue d'Ensemble de l'Infrastructure

L'infrastructure microservices résout les défis de communication, configuration et découverte dans un système distribué.

---

## 🔍 **EUREKA SERVER - Service Discovery**

### **Rôle Principal**
Registre centralisé qui permet aux microservices de se découvrir et communiquer entre eux sans connaître leurs adresses IP/ports fixes.

### **Problème Résolu**
```
❌ SANS Eureka:
- Employee Service veut appeler Department Service
- Doit connaître l'IP: http://192.168.1.100:8082
- Si le service redémarre sur un autre port/IP → ÉCHEC
- Configuration manuelle de toutes les adresses
- Pas de load balancing automatique

✅ AVEC Eureka:
- Services s'enregistrent automatiquement
- Communication par nom: http://department-service/api/departments
- Découverte automatique des instances
- Load balancing intégré
```

### **Actions Concrètes**

#### **1. Enregistrement des Services**
```java
// Dans chaque microservice
@EnableEurekaClient
@SpringBootApplication
public class EmployeeServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeServiceApplication.class, args);
    }
}
```

**Configuration:**
```yaml
# employee-service.yml
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
    register-with-eureka: true    # S'enregistrer dans Eureka
    fetch-registry: true          # Récupérer la liste des services
  instance:
    prefer-ip-address: true       # Utiliser IP au lieu du hostname
    lease-renewal-interval-in-seconds: 30  # Heartbeat toutes les 30s
```

#### **2. Découverte et Communication**
```java
// Feign Client utilise Eureka automatiquement
@FeignClient(name = "department-service")  // Nom du service dans Eureka
public interface DepartmentClient {
    @GetMapping("/api/departments/{id}")
    DepartmentDTO getDepartment(@PathVariable Long id);
}
```

#### **3. Load Balancing Automatique**
```java
// Si 3 instances de department-service sont enregistrées:
// - department-service:8082
// - department-service:8083  
// - department-service:8084
// Eureka fait du round-robin automatiquement
```

### **Objectifs Atteints**
- ✅ **Découverte automatique** des services
- ✅ **Résilience** - si un service tombe, il disparaît du registre
- ✅ **Scalabilité** - ajout/suppression d'instances transparent
- ✅ **Load balancing** intégré
- ✅ **Health monitoring** - heartbeat automatique

### **Dashboard Eureka**
```
URL: http://localhost:8761
Affiche:
- Tous les services enregistrés
- Nombre d'instances par service
- Status (UP/DOWN)
- Dernière communication (heartbeat)
```

---

## 🌐 **GATEWAY SERVICE - API Gateway**

### **Rôle Principal**
Point d'entrée unique pour tous les clients (frontend, mobile, APIs externes). Route les requêtes vers les bons microservices.

### **Problème Résolu**
```
❌ SANS Gateway:
- Frontend doit connaître tous les services:
  * http://localhost:8081/api/employees
  * http://localhost:8082/api/departments  
  * http://localhost:8083/api/paie
- Gestion CORS sur chaque service
- Authentification dupliquée partout
- Pas de rate limiting centralisé

✅ AVEC Gateway:
- Un seul point d'entrée: http://localhost:8080
- Routage automatique vers les services
- Sécurité centralisée
- Monitoring centralisé
```

### **Actions Concrètes**

#### **1. Routage Intelligent**
```yaml
# gateway-service.yml
spring:
  cloud:
    gateway:
      routes:
        # Route vers Employee Service
        - id: employee-service
          uri: lb://employee-service          # lb = load balancer via Eureka
          predicates:
            - Path=/api/employees/**
          
        # Route vers Department Service  
        - id: department-service
          uri: lb://department-service
          predicates:
            - Path=/api/departments/**
            
        # Route vers Payroll Service
        - id: payroll-service
          uri: lb://payroll-service
          predicates:
            - Path=/api/paie/**
```

#### **2. Load Balancing avec Eureka**
```java
// Gateway + Eureka = Load Balancing automatique
// Requête: GET http://localhost:8080/api/employees
// Gateway consulte Eureka pour "employee-service"
// Trouve 2 instances: 8081, 8082
// Route alternativement entre les deux
```

#### **3. Circuit Breaker Intégré**
```yaml
# Résilience avec Resilience4J
resilience4j:
  circuitbreaker:
    configs:
      default:
        slidingWindowSize: 10
        minimumNumberOfCalls: 5
        failureRateThreshold: 50
        waitDurationInOpenState: 10s
```

#### **4. Filtres Globaux**
```java
@Component
public class AuthenticationFilter implements GlobalFilter {
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Validation JWT sur toutes les requêtes
        String token = extractToken(exchange.getRequest());
        
        if (!isValidToken(token)) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        
        return chain.filter(exchange);
    }
}
```

### **Objectifs Atteints**
- ✅ **Point d'entrée unique** - simplification pour les clients
- ✅ **Load balancing** automatique via Eureka
- ✅ **Sécurité centralisée** - JWT validation
- ✅ **Rate limiting** et throttling
- ✅ **Monitoring centralisé** des requêtes
- ✅ **Circuit breaker** pour la résilience
- ✅ **Transformation de requêtes/réponses**

### **Exemple de Routage**
```
Client Request: GET http://localhost:8080/api/employees/123

Gateway Process:
1. Reçoit la requête
2. Analyse le path: /api/employees/**
3. Trouve la route: employee-service
4. Consulte Eureka pour les instances disponibles
5. Sélectionne une instance (load balancing)
6. Forwarde: GET http://employee-service-instance/api/employees/123
7. Retourne la réponse au client
```

---

## ⚙️ **CONFIG SERVER - Configuration Management**

### **Rôle Principal**
Centralise et externalise toutes les configurations des microservices. Permet la modification de configuration sans redéploiement.

### **Problème Résolu**
```
❌ SANS Config Server:
- Configuration dans chaque service (application.yml)
- Changement de DB → redéployer tous les services
- Configurations différentes par environnement (dev/prod)
- Pas de versioning des configurations
- Secrets hardcodés dans le code

✅ AVEC Config Server:
- Configuration centralisée dans Git
- Changement à chaud sans redémarrage
- Gestion par environnement (dev/staging/prod)
- Versioning avec Git
- Chiffrement des secrets
```

### **Actions Concrètes**

#### **1. Structure de Configuration**
```
config-repo/
├── application.yml              # Configuration commune à tous
├── employee-service.yml         # Spécifique à Employee Service
├── employee-service-dev.yml     # Employee Service en dev
├── employee-service-prod.yml    # Employee Service en prod
├── payroll-service.yml          # Spécifique à Payroll Service
└── gateway-service.yml          # Spécifique à Gateway
```

#### **2. Configuration Commune**
```yaml
# config-repo/application.yml
# Partagée par TOUS les services
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/

spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: rhuser
    password: '{cipher}AQA...'  # Chiffré par Config Server

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
```

#### **3. Configuration Spécifique**
```yaml
# config-repo/payroll-service.yml
app:
  payroll:
    cnss-rate: 0.0448           # 4.48%
    amo-rate: 0.0226            # 2.26%
    ir-bareme-1: 30000
    ir-taux-1: 0.00
    batch:
      cron: "0 0 1 * * ?"       # 1er de chaque mois
```

#### **4. Refresh Automatique**
```java
// Dans les services
@RefreshScope  // Permet le refresh à chaud
@Component
public class PayrollConfig {
    
    @Value("${app.payroll.cnss-rate}")
    private double cnssRate;
    
    // Actuator endpoint pour refresh:
    // POST /actuator/refresh
}
```

#### **5. Chiffrement des Secrets**
```bash
# Config Server chiffre automatiquement
curl -X POST http://localhost:8888/encrypt -d "password123"
# Retourne: {cipher}AQA9K8wNlaGVTZ5...

# Dans application.yml:
spring:
  datasource:
    password: '{cipher}AQA9K8wNlaGVTZ5...'
```

### **Objectifs Atteints**
- ✅ **Centralisation** - une source de vérité pour toutes les configs
- ✅ **Externalisation** - configuration hors du code
- ✅ **Environnements multiples** - dev/staging/prod
- ✅ **Versioning** - historique des changements via Git
- ✅ **Sécurité** - chiffrement des secrets
- ✅ **Refresh à chaud** - pas de redémarrage nécessaire
- ✅ **Audit** - qui a changé quoi et quand

### **Workflow de Configuration**
```
1. Développeur modifie config-repo/payroll-service.yml
2. Commit dans Git
3. Config Server détecte le changement
4. POST /actuator/refresh sur payroll-service
5. Service recharge sa configuration
6. Nouvelle configuration active sans redémarrage
```

---

## 🔄 **Interaction Entre les Composants**

### **Scénario Complet: Nouvelle Requête**

```
1. CLIENT → GATEWAY
   GET http://localhost:8080/api/employees/123

2. GATEWAY → EUREKA
   "Où sont les instances d'employee-service ?"
   
3. EUREKA → GATEWAY  
   "Instance disponible sur 192.168.1.100:8081"
   
4. GATEWAY → EMPLOYEE SERVICE
   GET http://192.168.1.100:8081/api/employees/123
   
5. EMPLOYEE SERVICE → CONFIG SERVER
   "Quelle est ma configuration actuelle ?"
   
6. CONFIG SERVER → EMPLOYEE SERVICE
   "Voici tes propriétés (DB, validation rules, etc.)"
   
7. EMPLOYEE SERVICE → DATABASE
   SELECT * FROM employees WHERE id = 123
   
8. Réponse remonte la chaîne jusqu'au client
```

### **Avantages de cette Architecture**

1. **Découplage** - Services indépendants
2. **Scalabilité** - Ajout d'instances transparent  
3. **Résilience** - Failure isolation
4. **Flexibilité** - Configuration dynamique
5. **Monitoring** - Visibilité centralisée
6. **Sécurité** - Point de contrôle unique
7. **Maintenance** - Déploiements indépendants

Cette infrastructure forme le socle robuste qui permet aux microservices de fonctionner ensemble de manière cohérente et résiliente.