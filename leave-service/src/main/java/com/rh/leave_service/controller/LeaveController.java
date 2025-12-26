package com.rh.leave_service.controller;

import com.rh.leave_service.dto.*;
import com.rh.leave_service.model.LeaveRequest;
import com.rh.leave_service.service.LeaveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Leave Management", description = "API pour la gestion des congés et demandes de congés")
public class LeaveController {

    private final LeaveService leaveService;

    @Operation(summary = "Créer une demande de congé", 
               description = "Crée une nouvelle demande de congé pour un employé")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Demande créée avec succès",
                    content = @Content(schema = @Schema(implementation = LeaveRequestDTO.class))),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "404", description = "Employé non trouvé"),
        @ApiResponse(responseCode = "409", description = "Conflit (solde insuffisant, dates qui chevauchent)")
    })
    @PostMapping
    public ResponseEntity<LeaveRequestDTO> createLeaveRequest(
            @Parameter(description = "Données de la demande de congé", required = true)
            @Valid @RequestBody LeaveRequest request) {
        
        log.info("=== CREATE LEAVE REQUEST ===");
        log.info("Received request: {}", request);
        log.info("Employee ID: {}", request.getEmployeeId());
        log.info("Leave Type: {}", request.getLeaveType());
        log.info("Start Date: {}", request.getStartDate());
        log.info("End Date: {}", request.getEndDate());
        log.info("Reason: {}", request.getReason());
        
        try {
            LeaveRequest created = leaveService.createLeaveRequest(request);
            log.info("Leave request created successfully with ID: {}", created.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(leaveService.toDTO(created));
        } catch (Exception e) {
            log.error("Error creating leave request: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Operation(summary = "Récupérer toutes les demandes de congé", 
               description = "Récupère la liste de toutes les demandes de congé avec pagination optionnelle")
    @ApiResponse(responseCode = "200", description = "Liste des demandes récupérée avec succès")
    @GetMapping
    public ResponseEntity<List<LeaveRequestDTO>> getAllLeaveRequests(
            @Parameter(description = "Numéro de page (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de la page", example = "20")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Champ de tri", example = "createdAt")
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Direction du tri", example = "desc")
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        try {
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            
            // For now, return all requests (pagination can be implemented later)
            List<LeaveRequestDTO> requests = leaveService.getAllLeaveRequests().stream()
                    .map(leaveService::toDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            log.error("Error getting all leave requests: {}", e.getMessage(), e);
            // Return empty list in case of error
            return ResponseEntity.ok(List.of());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeaveRequestDTO> getLeaveRequestById(@PathVariable Long id) {
        LeaveRequest request = leaveService.getLeaveRequestById(id);
        return ResponseEntity.ok(leaveService.toDTO(request));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<LeaveRequestDTO>> getLeaveRequestsByEmployee(@PathVariable Long employeeId) {
        List<LeaveRequestDTO> requests = leaveService.getLeaveRequestsByEmployee(employeeId).stream()
                .map(leaveService::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<LeaveRequestDTO>> getPendingLeaveRequests() {
        List<LeaveRequestDTO> requests = leaveService.getPendingLeaveRequests().stream()
                .map(leaveService::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(requests);
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<LeaveRequestDTO> approveLeaveRequest(
            @PathVariable Long id,
            @RequestBody(required = false) LeaveApprovalDTO approvalDTO) {
        String comment = approvalDTO != null ? approvalDTO.getComment() : null;
        LeaveRequest approved = leaveService.approveLeaveRequest(id, comment);
        return ResponseEntity.ok(leaveService.toDTO(approved));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<LeaveRequestDTO> rejectLeaveRequest(
            @PathVariable Long id,
            @RequestBody LeaveApprovalDTO approvalDTO) {
        LeaveRequest rejected = leaveService.rejectLeaveRequest(id, approvalDTO.getComment());
        return ResponseEntity.ok(leaveService.toDTO(rejected));
    }

    @Operation(summary = "Modifier une demande de congé",
               description = "Modifie une demande de congé existante (uniquement si en attente)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Demande modifiée avec succès"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "404", description = "Demande non trouvée"),
        @ApiResponse(responseCode = "409", description = "La demande ne peut pas être modifiée")
    })
    @PutMapping("/{id}")
    public ResponseEntity<LeaveRequestDTO> updateLeaveRequest(
            @Parameter(description = "ID de la demande", required = true)
            @PathVariable Long id,
            @Parameter(description = "Nouvelles données de la demande", required = true)
            @Valid @RequestBody LeaveRequest request) {
        
        log.info("Updating leave request {}", id);
        LeaveRequest updated = leaveService.updateLeaveRequest(id, request);
        return ResponseEntity.ok(leaveService.toDTO(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLeaveRequest(@PathVariable Long id) {
        leaveService.deleteLeaveRequest(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistics")
    public ResponseEntity<LeaveStatisticsDTO> getStatistics() {
        try {
            return ResponseEntity.ok(leaveService.getStatistics());
        } catch (Exception e) {
            log.error("Error getting statistics: {}", e.getMessage(), e);
            // Return default statistics in case of error
            LeaveStatisticsDTO defaultStats = new LeaveStatisticsDTO();
            defaultStats.setEnAttente(0L);
            defaultStats.setApprouves(0L);
            defaultStats.setRejetes(0L);
            defaultStats.setTotalDemandes(0L);
            defaultStats.setTotalJours(0L);
            return ResponseEntity.ok(defaultStats);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Leave Service is running");
    }

    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Leave Service test endpoint - OK");
    }

    @Operation(summary = "Réinitialiser le solde d'un employé",
               description = "Permet au RH de réinitialiser la durée annuelle et le solde d'un employé")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Solde réinitialisé avec succès"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "404", description = "Employé non trouvé")
    })
    @PutMapping("/balance/{employeeId}/reset")
    public ResponseEntity<LeaveBalanceDTO> resetEmployeeBalance(
            @Parameter(description = "ID de l'employé", required = true)
            @PathVariable Long employeeId,
            @Parameter(description = "Nouvelle durée annuelle en jours", required = true)
            @RequestParam Integer allocatedDays) {
        
        log.info("Resetting balance for employee {} with {} days", employeeId, allocatedDays);
        
        if (allocatedDays < 0 || allocatedDays > 365) {
            throw new IllegalArgumentException("La durée annuelle doit être entre 0 et 365 jours");
        }
        
        LeaveBalanceDTO balance = leaveService.resetEmployeeBalance(employeeId, allocatedDays);
        return ResponseEntity.ok(balance);
    }
}
