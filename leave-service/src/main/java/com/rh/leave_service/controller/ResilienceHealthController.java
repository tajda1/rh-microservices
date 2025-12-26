package com.rh.leave_service.controller;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Endpoint pour monitorer l'état de Resilience4J
 */
@RestController
@RequestMapping("/api/resilience")
@RequiredArgsConstructor
@Slf4j
public class ResilienceHealthController {

    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final RetryRegistry retryRegistry;

    /**
     * Obtenir l'état de tous les circuit breakers
     */
    @GetMapping("/circuit-breakers")
    public ResponseEntity<Map<String, Object>> getCircuitBreakersStatus() {
        Map<String, Object> status = new HashMap<>();
        
        circuitBreakerRegistry.getAllCircuitBreakers().forEach(cb -> {
            Map<String, Object> cbStatus = new HashMap<>();
            cbStatus.put("state", cb.getState().toString());
            cbStatus.put("failureRate", cb.getMetrics().getFailureRate());
            cbStatus.put("slowCallRate", cb.getMetrics().getSlowCallRate());
            cbStatus.put("numberOfBufferedCalls", cb.getMetrics().getNumberOfBufferedCalls());
            cbStatus.put("numberOfFailedCalls", cb.getMetrics().getNumberOfFailedCalls());
            cbStatus.put("numberOfSuccessfulCalls", cb.getMetrics().getNumberOfSuccessfulCalls());
            cbStatus.put("numberOfSlowCalls", cb.getMetrics().getNumberOfSlowCalls());
            
            status.put(cb.getName(), cbStatus);
        });
        
        return ResponseEntity.ok(status);
    }

    /**
     * Obtenir l'état d'un circuit breaker spécifique
     */
    @GetMapping("/circuit-breakers/{name}")
    public ResponseEntity<Map<String, Object>> getCircuitBreakerStatus(@PathVariable String name) {
        try {
            CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker(name);
            
            Map<String, Object> status = new HashMap<>();
            status.put("name", cb.getName());
            status.put("state", cb.getState().toString());
            status.put("failureRate", cb.getMetrics().getFailureRate());
            status.put("slowCallRate", cb.getMetrics().getSlowCallRate());
            status.put("numberOfBufferedCalls", cb.getMetrics().getNumberOfBufferedCalls());
            status.put("numberOfFailedCalls", cb.getMetrics().getNumberOfFailedCalls());
            status.put("numberOfSuccessfulCalls", cb.getMetrics().getNumberOfSuccessfulCalls());
            status.put("numberOfSlowCalls", cb.getMetrics().getNumberOfSlowCalls());
            status.put("numberOfNotPermittedCalls", cb.getMetrics().getNumberOfNotPermittedCalls());
            
            return ResponseEntity.ok(status);
        } catch (Exception e) {
            log.error("Circuit breaker {} not found", name);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtenir l'état de tous les retries
     */
    @GetMapping("/retries")
    public ResponseEntity<Map<String, Object>> getRetriesStatus() {
        Map<String, Object> status = new HashMap<>();
        
        retryRegistry.getAllRetries().forEach(retry -> {
            Map<String, Object> retryStatus = new HashMap<>();
            retryStatus.put("numberOfSuccessfulCallsWithoutRetryAttempt", 
                retry.getMetrics().getNumberOfSuccessfulCallsWithoutRetryAttempt());
            retryStatus.put("numberOfSuccessfulCallsWithRetryAttempt", 
                retry.getMetrics().getNumberOfSuccessfulCallsWithRetryAttempt());
            retryStatus.put("numberOfFailedCallsWithoutRetryAttempt", 
                retry.getMetrics().getNumberOfFailedCallsWithoutRetryAttempt());
            retryStatus.put("numberOfFailedCallsWithRetryAttempt", 
                retry.getMetrics().getNumberOfFailedCallsWithRetryAttempt());
            
            status.put(retry.getName(), retryStatus);
        });
        
        return ResponseEntity.ok(status);
    }

    /**
     * Obtenir l'état d'un retry spécifique
     */
    @GetMapping("/retries/{name}")
    public ResponseEntity<Map<String, Object>> getRetryStatus(@PathVariable String name) {
        try {
            Retry retry = retryRegistry.retry(name);
            
            Map<String, Object> status = new HashMap<>();
            status.put("name", retry.getName());
            status.put("numberOfSuccessfulCallsWithoutRetryAttempt", 
                retry.getMetrics().getNumberOfSuccessfulCallsWithoutRetryAttempt());
            status.put("numberOfSuccessfulCallsWithRetryAttempt", 
                retry.getMetrics().getNumberOfSuccessfulCallsWithRetryAttempt());
            status.put("numberOfFailedCallsWithoutRetryAttempt", 
                retry.getMetrics().getNumberOfFailedCallsWithoutRetryAttempt());
            status.put("numberOfFailedCallsWithRetryAttempt", 
                retry.getMetrics().getNumberOfFailedCallsWithRetryAttempt());
            
            return ResponseEntity.ok(status);
        } catch (Exception e) {
            log.error("Retry {} not found", name);
            return ResponseEntity.notFound().build();
        }
    }
}
