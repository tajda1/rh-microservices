package com.rh.payroll_service.client;

import com.rh.payroll_service.dto.LeaveDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collections;
import java.util.List;

@FeignClient(name = "leave-service")
public interface LeaveClient {

    @GetMapping("/api/leaves/employee/{employeeId}")
    @CircuitBreaker(name = "leaveService", fallbackMethod = "getLeavesByEmployeeFallback")
    List<LeaveDTO> getLeavesByEmployee(@PathVariable("employeeId") Long employeeId);

    @GetMapping("/api/leaves/employee/{employeeId}/period")
    @CircuitBreaker(name = "leaveService", fallbackMethod = "getLeavesByPeriodFallback")
    List<LeaveDTO> getLeavesByPeriod(
            @PathVariable("employeeId") Long employeeId,
            @RequestParam("month") Integer month,
            @RequestParam("year") Integer year
    );

    default List<LeaveDTO> getLeavesByEmployeeFallback(Long employeeId, Exception e) {
        // Retourne une liste vide en cas d'erreur pour ne pas bloquer le calcul de paie
        return Collections.emptyList();
    }

    default List<LeaveDTO> getLeavesByPeriodFallback(Long employeeId, Integer month, Integer year, Exception e) {
        // Retourne une liste vide en cas d'erreur pour ne pas bloquer le calcul de paie
        return Collections.emptyList();
    }
}
