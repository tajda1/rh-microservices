# Processus de Développement - Microservices RH

## 🏗️ Méthodologie de Développement

### **1. Architecture First Approach**

#### **Phase 1: Conception de l'Architecture**
```
1. Identification des domaines métier (DDD)
   ├── Authentification & Autorisation
   ├── Gestion des Employés
   ├── Départements & Organisation
   ├── Paie & Calculs
   ├── Congés & Absences
   └── Notifications & Communication

2. Définition des bounded contexts
3. Conception des APIs (API First)
4. Choix des patterns (CQRS, Event Sourcing, Saga)
```

#### **Phase 2: Infrastructure Setup**
```
1. Service Discovery (Eureka)
2. Configuration Management (Config Server)
3. API Gateway (Spring Cloud Gateway)
4. Database per Service
5. Message Broker (RabbitMQ)
```

---

### **2. Développement par Service**

#### **Template de Développement par Microservice**

```java
// Structure standard pour chaque service
src/main/java/com/rh/{service-name}/
├── controller/          // REST Controllers
├── service/            // Business Logic
├── repository/         // Data Access
├── model/             // Entities & DTOs
├── config/            // Configuration Classes
├── client/            // Feign Clients
└── exception/         // Custom Exceptions
```

#### **Étapes de Développement**

**1. Modèle de Données**
```java
// Exemple: Employee Entity
@Entity
@Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "First name is required")
    private String firstName;
    
    @Email(message = "Invalid email format")
    private String email;
    
    @Min(value = 1500, message = "Minimum salary is 1500")
    @Max(value = 100000, message = "Maximum salary is 100000")
    private BigDecimal salary;
    
    // Getters, setters, constructors
}
```

**2. Repository Layer**
```java
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByDepartmentId(Long departmentId);
    List<Employee> findByFirstNameContainingIgnoreCase(String firstName);
    
    @Query("SELECT e FROM Employee e WHERE e.salary BETWEEN :min AND :max")
    List<Employee> findBySalaryRange(@Param("min") BigDecimal min, 
                                   @Param("max") BigDecimal max);
}
```

**3. Service Layer**
```java
@Service
@Transactional
public class EmployeeService {
    
    private final EmployeeRepository employeeRepository;
    private final DepartmentClient departmentClient; // Feign Client
    
    public EmployeeDTO createEmployee(CreateEmployeeRequest request) {
        // 1. Validation métier
        validateEmployee(request);
        
        // 2. Vérification département (appel inter-service)
        DepartmentDTO department = departmentClient.getDepartment(request.getDepartmentId());
        
        // 3. Création entité
        Employee employee = mapToEntity(request);
        Employee saved = employeeRepository.save(employee);
        
        // 4. Publication événement (optionnel)
        publishEmployeeCreatedEvent(saved);
        
        return mapToDTO(saved);
    }
    
    private void validateEmployee(CreateEmployeeRequest request) {
        // Validation métier spécifique
        if (request.getSalary().compareTo(BigDecimal.valueOf(1500)) < 0) {
            throw new InvalidSalaryException("Salary too low");
        }
    }
}
```

**4. Controller Layer**
```java
@RestController
@RequestMapping("/api/employees")
@Validated
public class EmployeeController {
    
    private final EmployeeService employeeService;
    
    @PostMapping
    public ResponseEntity<EmployeeDTO> createEmployee(
            @Valid @RequestBody CreateEmployeeRequest request) {
        EmployeeDTO created = employeeService.createEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @GetMapping
    public ResponseEntity<Page<EmployeeDTO>> getEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<EmployeeDTO> employees = employeeService.getEmployees(pageable);
        return ResponseEntity.ok(employees);
    }
}
```

---

### **3. Communication Inter-Services**

#### **Feign Client Configuration**
```java
@FeignClient(name = "department-service", fallback = DepartmentClientFallback.class)
public interface DepartmentClient {
    
    @GetMapping("/api/departments/{id}")
    DepartmentDTO getDepartment(@PathVariable Long id);
    
    @GetMapping("/api/departments/{id}/employees")
    List<EmployeeDTO> getDepartmentEmployees(@PathVariable Long id);
}

// Fallback pour résilience
@Component
public class DepartmentClientFallback implements DepartmentClient {
    
    @Override
    public DepartmentDTO getDepartment(Long id) {
        return DepartmentDTO.builder()
                .id(id)
                .name("Unknown Department")
                .build();
    }
}
```

#### **Circuit Breaker Configuration**
```yaml
resilience4j:
  circuitbreaker:
    instances:
      departmentService:
        registerHealthIndicator: true
        slidingWindowSize: 10
        minimumNumberOfCalls: 5
        permittedNumberOfCallsInHalfOpenState: 3
        automaticTransitionFromOpenToHalfOpenEnabled: true
        waitDurationInOpenState: 10s
        failureRateThreshold: 50
```

---

### **4. Gestion des Événements**

#### **Event Publishing**
```java
@Component
public class EmployeeEventPublisher {
    
    private final RabbitTemplate rabbitTemplate;
    
    public void publishEmployeeCreated(Employee employee) {
        EmployeeCreatedEvent event = EmployeeCreatedEvent.builder()
                .employeeId(employee.getId())
                .email(employee.getEmail())
                .departmentId(employee.getDepartmentId())
                .timestamp(LocalDateTime.now())
                .build();
                
        rabbitTemplate.convertAndSend("employee.events", "employee.created", event);
    }
}
```

#### **Event Listening**
```java
@RabbitListener(queues = "notification.employee.events")
public class EmployeeEventListener {
    
    private final NotificationService notificationService;
    
    @RabbitHandler
    public void handleEmployeeCreated(EmployeeCreatedEvent event) {
        // Envoyer email de bienvenue
        notificationService.sendWelcomeEmail(event.getEmail());
    }
}
```

---

### **5. Configuration et Sécurité**

#### **Configuration Centralisée**
```yaml
# config-repo/employee-service.yml
app:
  employee:
    max-salary: 100000
    min-salary: 1500
    validation:
      email-pattern: "^[A-Za-z0-9+_.-]+@(.+)$"
    positions:
      - DEVELOPER
      - MANAGER
      - HR_SPECIALIST
```

#### **Sécurité JWT**
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf().disable()
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/employees/**").hasAnyRole("HR", "ADMIN")
                .requestMatchers("/actuator/**").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt());
        
        return http.build();
    }
}
```

---

### **6. Tests et Qualité**

#### **Tests Unitaires**
```java
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    
    @Mock
    private EmployeeRepository employeeRepository;
    
    @Mock
    private DepartmentClient departmentClient;
    
    @InjectMocks
    private EmployeeService employeeService;
    
    @Test
    void shouldCreateEmployee_WhenValidRequest() {
        // Given
        CreateEmployeeRequest request = createValidRequest();
        DepartmentDTO department = createDepartment();
        
        when(departmentClient.getDepartment(1L)).thenReturn(department);
        when(employeeRepository.save(any())).thenReturn(createEmployee());
        
        // When
        EmployeeDTO result = employeeService.createEmployee(request);
        
        // Then
        assertThat(result.getFirstName()).isEqualTo("John");
        verify(employeeRepository).save(any(Employee.class));
    }
}
```

#### **Tests d'Intégration**
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "eureka.client.enabled=false"
})
class EmployeeControllerIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void shouldCreateEmployee_EndToEnd() {
        // Given
        CreateEmployeeRequest request = createValidRequest();
        
        // When
        ResponseEntity<EmployeeDTO> response = restTemplate.postForEntity(
            "/api/employees", request, EmployeeDTO.class);
        
        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getFirstName()).isEqualTo("John");
    }
}
```

---

### **7. Monitoring et Observabilité**

#### **Actuator Configuration**
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: always
  metrics:
    export:
      prometheus:
        enabled: true
```

#### **Custom Health Indicators**
```java
@Component
public class DatabaseHealthIndicator implements HealthIndicator {
    
    private final EmployeeRepository employeeRepository;
    
    @Override
    public Health health() {
        try {
            long count = employeeRepository.count();
            return Health.up()
                    .withDetail("employees.count", count)
                    .build();
        } catch (Exception e) {
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
```

---

### **8. Déploiement et DevOps**

#### **Dockerfile**
```dockerfile
FROM openjdk:17-jre-slim

COPY target/employee-service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "/app.jar"]
```

#### **Docker Compose**
```yaml
version: '3.8'
services:
  employee-service:
    build: ./employee-service
    ports:
      - "8081:8081"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=http://eureka-server:8761/eureka
    depends_on:
      - mysql
      - eureka-server
```

---

## 🎯 Bonnes Pratiques Appliquées

1. **Domain-Driven Design** - Bounded contexts clairs
2. **API First** - Contrats définis avant implémentation
3. **Database per Service** - Isolation des données
4. **Event-Driven Architecture** - Communication asynchrone
5. **Circuit Breaker Pattern** - Résilience
6. **Configuration Externalisée** - 12-Factor App
7. **Monitoring Intégré** - Observabilité dès le début
8. **Tests Automatisés** - Qualité et confiance
9. **Security by Design** - JWT et RBAC
10. **Containerisation** - Déploiement uniforme