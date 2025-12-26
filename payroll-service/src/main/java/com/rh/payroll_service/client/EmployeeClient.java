package com.rh.payroll_service.client;

import com.rh.payroll_service.dto.EmployeeDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "employee-service")
public interface EmployeeClient {

    @GetMapping("/api/employees/{id}")
    @CircuitBreaker(name = "employeeService", fallbackMethod = "getEmployeeFallback")
    EmployeeDTO getEmployeeById(@PathVariable("id") Long id);

    @GetMapping("/api/employees")
    @CircuitBreaker(name = "employeeService", fallbackMethod = "getAllEmployeesFallback")
    List<EmployeeDTO> getAllEmployees();

    @GetMapping("/api/employees/statut/{statut}")
    @CircuitBreaker(name = "employeeService", fallbackMethod = "getEmployeesByStatusFallback")
    List<EmployeeDTO> getEmployeesByStatus(@PathVariable("statut") String status);

    default EmployeeDTO getEmployeeFallback(Long id, Exception e) {
        throw new RuntimeException("Service Employé indisponible. Impossible de récupérer l'employé " + id, e);
    }

    default List<EmployeeDTO> getAllEmployeesFallback(Exception e) {
        throw new RuntimeException("Service Employé indisponible. Impossible de récupérer la liste des employés", e);
    }

    default List<EmployeeDTO> getEmployeesByStatusFallback(String status, Exception e) {
        throw new RuntimeException("Service Employé indisponible. Impossible de récupérer les employés par statut", e);
    }
}
