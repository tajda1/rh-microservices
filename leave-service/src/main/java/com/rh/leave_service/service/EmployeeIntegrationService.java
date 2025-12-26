package com.rh.leave_service.service;

import com.rh.leave_service.client.EmployeeClient;
import com.rh.leave_service.dto.EmployeeDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeIntegrationService {

    private final EmployeeClient employeeClient;
    private final EmployeeCacheService employeeCacheService;

    @CircuitBreaker(name = "employee-service", fallbackMethod = "getEmployeeFallback")
    @Retry(name = "employee-service")
    public EmployeeDTO getEmployeeById(Long employeeId) {
        try {
            EmployeeDTO employee = employeeClient.getEmployeeById(employeeId);
            if (employee == null) {
                log.warn("Employee {} not found, using fallback", employeeId);
                return createFallbackEmployee(employeeId);
            }
            // Mettre en cache le dernier état connu
            employeeCacheService.cacheEmployee(employee);
            log.debug("Employee {} data cached successfully", employeeId);
            return employee;
        } catch (Exception e) {
            log.error("Error fetching employee {}: {}, using fallback", employeeId, e.getMessage());
            throw e; // Let Resilience4j handle the exception and trigger fallback
        }
    }

    private EmployeeDTO getEmployeeFallback(Long employeeId, Exception ex) {
        log.warn("Circuit breaker activated for employee {}: {}", employeeId, ex.getMessage());

        // Essayer de récupérer depuis le cache
        return employeeCacheService.getCachedEmployee(employeeId)
                .map(cachedEmployee -> {
                    log.info("Using cached data for employee {}: {} {}",
                            employeeId, cachedEmployee.getPrenom(), cachedEmployee.getNom());
                    return cachedEmployee;
                })
                .orElseGet(() -> {
                    log.warn("No cached data available for employee {}, using generic fallback", employeeId);
                    return createFallbackEmployee(employeeId);
                });
    }

    private EmployeeDTO createFallbackEmployee(Long employeeId) {
        // Return a minimal employee object for fallback
        EmployeeDTO fallback = new EmployeeDTO();
        fallback.setId(employeeId);
        fallback.setPrenom("Employé");
        fallback.setNom("Inconnu");
        log.debug("Created generic fallback employee for ID: {}", employeeId);
        return fallback;
    }
}
