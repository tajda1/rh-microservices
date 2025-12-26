package com.rh.leave_service.resilience;

import com.rh.leave_service.client.EmployeeClient;
import com.rh.leave_service.dto.EmployeeDTO;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/**
 * Tests d'intégration pour Resilience4J
 * Vérifie le comportement du Circuit Breaker et Retry
 */
@SpringBootTest
class Resilience4jIntegrationTest {

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @MockBean
    private EmployeeClient employeeClient;

    @Test
    void testCircuitBreakerExists() {
        // Vérifier que le circuit breaker est bien configuré
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("employee-service");

        assertNotNull(circuitBreaker);
        assertEquals("employee-service", circuitBreaker.getName());
        assertEquals(CircuitBreaker.State.CLOSED, circuitBreaker.getState());
    }

    @Test
    void testCircuitBreakerMetrics() {
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("employee-service");

        // Vérifier les métriques initiales
        assertNotNull(circuitBreaker.getMetrics());
        // Failure rate can be -1 if not enough calls have been made
        float failureRate = circuitBreaker.getMetrics().getFailureRate();
        assertTrue(failureRate >= 0 || failureRate == -1.0f);
        assertTrue(circuitBreaker.getMetrics().getNumberOfBufferedCalls() >= 0);
    }

    @Autowired
    private com.rh.leave_service.service.EmployeeIntegrationService employeeIntegrationService;

    @Test
    void testFallbackBehavior() {
        // Simuler une erreur du service
        when(employeeClient.getEmployeeById(anyLong()))
                .thenThrow(new RuntimeException("Service unavailable"));

        // Le fallback devrait retourner un employé par défaut via le service
        // d'intégration
        EmployeeDTO fallback = employeeIntegrationService.getEmployeeById(1L);

        assertNotNull(fallback);
        assertEquals(1L, fallback.getId());
        assertEquals("Employé", fallback.getPrenom());
        assertEquals("Inconnu", fallback.getNom());
    }

    @Test
    void testCircuitBreakerConfiguration() {
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("employee-service");

        // Vérifier la configuration
        var config = circuitBreaker.getCircuitBreakerConfig();

        assertNotNull(config);
        assertEquals(50.0f, config.getFailureRateThreshold());
        assertEquals(10, config.getSlidingWindowSize());
        assertEquals(5, config.getMinimumNumberOfCalls());
    }
}
