package com.rh.leave_service.controller;

import com.rh.leave_service.dto.LeaveBalanceDTO;
import com.rh.leave_service.service.LeaveBalanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Year;

@RestController
@RequestMapping("/api/leaves/balance")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Leave Balance", description = "API de gestion des soldes de congés")
public class LeaveBalanceController {

    private final LeaveBalanceService leaveBalanceService;

    @GetMapping("/{employeeId}")
    @Operation(summary = "Obtenir le solde de congés d'un employé")
    public ResponseEntity<LeaveBalanceDTO> getLeaveBalance(
            @PathVariable Long employeeId,
            @RequestParam(required = false) Integer year) {
        
        int targetYear = (year != null) ? year : Year.now().getValue();
        log.info("Getting leave balance for employee {} for year {}", employeeId, targetYear);
        
        LeaveBalanceDTO balance = leaveBalanceService.getBalanceDTO(employeeId, targetYear);
        return ResponseEntity.ok(balance);
    }

    @PostMapping("/{employeeId}/initialize")
    @Operation(summary = "Initialiser le solde de congés d'un employé")
    public ResponseEntity<LeaveBalanceDTO> initializeBalance(
            @PathVariable Long employeeId,
            @RequestParam(required = false) Integer year) {
        
        int targetYear = (year != null) ? year : Year.now().getValue();
        log.info("Initializing leave balance for employee {} for year {}", employeeId, targetYear);
        
        LeaveBalanceDTO balance = leaveBalanceService.getBalanceDTO(employeeId, targetYear);
        return ResponseEntity.ok(balance);
    }
}
