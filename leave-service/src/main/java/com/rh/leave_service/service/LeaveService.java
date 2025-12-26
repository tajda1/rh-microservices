package com.rh.leave_service.service;

import com.rh.leave_service.config.LeaveBusinessConfig;
import com.rh.leave_service.dto.*;
import com.rh.leave_service.enums.LeaveStatus;
import com.rh.leave_service.exception.*;
import com.rh.leave_service.model.LeaveBalance;
import com.rh.leave_service.model.LeaveRequest;
import com.rh.leave_service.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.util.stream.Collectors;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceService leaveBalanceService;
    private final LeaveBusinessConfig businessConfig;
    private final EmployeeIntegrationService employeeIntegrationService;

    @CacheEvict(value = { "leave-statistics", "leave-requests-by-employee" }, allEntries = true)
    public LeaveRequest createLeaveRequest(LeaveRequest request) {
        log.info("Creating leave request for employee {}", request.getEmployeeId());

        // Validate employee exists
        EmployeeDTO employee = employeeIntegrationService.getEmployeeById(request.getEmployeeId());
        request.setEmployeeName(employee.getPrenom() + " " + employee.getNom());

        // Validate business rules
        validateBasicBusinessRules(request);

        // Validate dates
        validateDates(request);

        // Calculate duration (excluding weekends if configured)
        int duration = calculateLeaveDuration(request.getStartDate(), request.getEndDate());
        request.setDuration(duration);

        // Check for overlapping leaves
        List<LeaveRequest> overlapping = leaveRequestRepository.findOverlappingApprovedLeaves(
                request.getEmployeeId(), request.getStartDate(), request.getEndDate());
        if (!overlapping.isEmpty()) {
            throw new InvalidLeaveDatesException("La demande chevauche avec un congé déjà approuvé");
        }

        // Check balance
        LeaveBalance balance = leaveBalanceService.getOrCreateBalance(
                request.getEmployeeId(), Year.now().getValue());
        if (balance.getRemainingDays() < duration) {
            throw new InsufficientLeaveBalanceException(duration, balance.getRemainingDays());
        }

        // Check pending requests limit (max 5)
        long pendingCount = leaveRequestRepository.countByEmployeeIdAndStatus(
                request.getEmployeeId(), LeaveStatus.EN_ATTENTE);
        if (pendingCount >= 5) {
            throw new IllegalStateException("Nombre maximum de demandes en attente atteint (5)");
        }

        request.setStatus(LeaveStatus.EN_ATTENTE);
        LeaveRequest saved = leaveRequestRepository.save(request);

        log.info("Leave request created successfully with ID: {}", saved.getId());
        return saved;
    }

    private void validateBasicBusinessRules(LeaveRequest request) {
        // Validate advance notice (minimum 1 day)
        long daysInAdvance = ChronoUnit.DAYS.between(LocalDate.now(), request.getStartDate());
        if (daysInAdvance < 1) {
            throw new InvalidLeaveDatesException("La demande doit être faite au moins 1 jour à l'avance");
        }

        // Validate maximum consecutive days (30 days max)
        int duration = calculateLeaveDuration(request.getStartDate(), request.getEndDate());
        if (duration > 30) {
            throw new InvalidLeaveDatesException("Durée maximale de congés consécutifs: 30 jours");
        }
    }

    private int calculateLeaveDuration(LocalDate startDate, LocalDate endDate) {
        // Simple calculation including all days (weekends included)
        return (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }

    private void validateDates(LeaveRequest request) {
        if (request.getStartDate() == null || request.getEndDate() == null) {
            throw new InvalidLeaveDatesException("Les dates de début et de fin sont obligatoires");
        }

        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new InvalidLeaveDatesException("La date de début doit être antérieure à la date de fin");
        }

        if (request.getStartDate().isBefore(LocalDate.now())) {
            throw new InvalidLeaveDatesException("La date de début ne peut pas être dans le passé");
        }

        // Validate reasonable future date (not more than 1 year ahead)
        if (request.getStartDate().isAfter(LocalDate.now().plusYears(1))) {
            throw new InvalidLeaveDatesException("La date de début ne peut pas être plus d'un an dans le futur");
        }
    }

    @CacheEvict(value = { "leave-statistics", "leave-requests-by-employee" }, allEntries = true)
    public LeaveRequest approveLeaveRequest(Long id, String comment) {
        log.info("Approving leave request {}", id);

        LeaveRequest request = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new LeaveNotFoundException(id));

        if (request.getStatus() != LeaveStatus.EN_ATTENTE) {
            throw new IllegalStateException("Seules les demandes en attente peuvent être approuvées");
        }

        request.setStatus(LeaveStatus.APPROUVE);
        request.setApprovedAt(LocalDateTime.now());
        request.setHrComment(comment);

        // Deduct from balance
        leaveBalanceService.deductDays(request.getEmployeeId(), request.getDuration(), request.getLeaveType());

        LeaveRequest saved = leaveRequestRepository.save(request);
        log.info("Leave request {} approved successfully", id);

        return saved;
    }

    @CacheEvict(value = { "leave-statistics", "leave-requests-by-employee" }, allEntries = true)
    public LeaveRequest rejectLeaveRequest(Long id, String comment) {
        log.info("Rejecting leave request {}", id);

        LeaveRequest request = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new LeaveNotFoundException(id));

        if (request.getStatus() != LeaveStatus.EN_ATTENTE) {
            throw new IllegalStateException("Seules les demandes en attente peuvent être rejetées");
        }

        if (comment == null || comment.trim().isEmpty()) {
            throw new IllegalArgumentException("Un motif de rejet est obligatoire");
        }

        request.setStatus(LeaveStatus.REJETE);
        request.setHrComment(comment.trim());

        LeaveRequest saved = leaveRequestRepository.save(request);
        log.info("Leave request {} rejected successfully", id);

        return saved;
    }

    @Transactional(readOnly = true)
    public List<LeaveRequest> getAllLeaveRequests() {
        return leaveRequestRepository.findAll();
    }

    @Transactional(readOnly = true)
    public LeaveRequest getLeaveRequestById(Long id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() -> new LeaveNotFoundException(id));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "leave-requests-by-employee", key = "#employeeId")
    public List<LeaveRequest> getLeaveRequestsByEmployee(Long employeeId) {
        log.debug("Fetching leave requests for employee {}", employeeId);
        return leaveRequestRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    @Transactional(readOnly = true)
    public List<LeaveRequest> getPendingLeaveRequests() {
        return leaveRequestRepository.findByStatus(LeaveStatus.EN_ATTENTE);
    }

    @CacheEvict(value = { "leave-statistics", "leave-requests-by-employee" }, allEntries = true)
    public LeaveRequest updateLeaveRequest(Long id, LeaveRequest updatedRequest) {
        log.info("Updating leave request {}", id);

        LeaveRequest existingRequest = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new LeaveNotFoundException(id));

        // Only pending requests can be updated
        if (existingRequest.getStatus() != LeaveStatus.EN_ATTENTE) {
            throw new IllegalStateException("Seules les demandes en attente peuvent être modifiées");
        }

        // Validate employee exists
        EmployeeDTO employee = employeeIntegrationService.getEmployeeById(updatedRequest.getEmployeeId());

        // Validate dates
        validateDates(updatedRequest);

        // Calculate new duration
        int duration = calculateLeaveDuration(updatedRequest.getStartDate(), updatedRequest.getEndDate());

        // Check for overlapping leaves (excluding current request)
        List<LeaveRequest> overlapping = leaveRequestRepository.findOverlappingApprovedLeaves(
                updatedRequest.getEmployeeId(), updatedRequest.getStartDate(), updatedRequest.getEndDate());
        overlapping = overlapping.stream()
                .filter(req -> !req.getId().equals(id))
                .collect(Collectors.toList());

        if (!overlapping.isEmpty()) {
            throw new InvalidLeaveDatesException("La demande chevauche avec un congé déjà approuvé");
        }

        // Check balance
        LeaveBalance balance = leaveBalanceService.getOrCreateBalance(
                updatedRequest.getEmployeeId(), Year.now().getValue());
        if (balance.getRemainingDays() < duration) {
            throw new InsufficientLeaveBalanceException(duration, balance.getRemainingDays());
        }

        // Update fields
        existingRequest.setEmployeeId(updatedRequest.getEmployeeId());
        existingRequest.setEmployeeName(employee.getPrenom() + " " + employee.getNom());
        existingRequest.setLeaveType(updatedRequest.getLeaveType());
        existingRequest.setStartDate(updatedRequest.getStartDate());
        existingRequest.setEndDate(updatedRequest.getEndDate());
        existingRequest.setDuration(duration);
        existingRequest.setReason(updatedRequest.getReason());

        LeaveRequest saved = leaveRequestRepository.save(existingRequest);
        log.info("Leave request {} updated successfully", id);

        return saved;
    }

    @CacheEvict(value = { "leave-statistics", "leave-requests-by-employee" }, allEntries = true)
    public void deleteLeaveRequest(Long id) {
        log.info("Deleting leave request {}", id);

        LeaveRequest request = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new LeaveNotFoundException(id));

        if (request.getStatus() != LeaveStatus.EN_ATTENTE) {
            throw new IllegalStateException("Seules les demandes en attente peuvent être supprimées");
        }

        leaveRequestRepository.deleteById(id);
        log.info("Leave request {} deleted successfully", id);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "leave-statistics")
    public LeaveStatisticsDTO getStatistics() {
        log.debug("Calculating leave statistics");
        List<LeaveRequest> allRequests = leaveRequestRepository.findAll();

        long enAttente = allRequests.stream()
                .filter(r -> r.getStatus() == LeaveStatus.EN_ATTENTE)
                .count();

        long approuves = allRequests.stream()
                .filter(r -> r.getStatus() == LeaveStatus.APPROUVE)
                .count();

        long rejetes = allRequests.stream()
                .filter(r -> r.getStatus() == LeaveStatus.REJETE)
                .count();

        long totalJours = allRequests.stream()
                .filter(r -> r.getStatus() == LeaveStatus.APPROUVE)
                .mapToLong(r -> r.getDuration() != null ? r.getDuration() : 0)
                .sum();

        return LeaveStatisticsDTO.builder()
                .enAttente(enAttente)
                .approuves(approuves)
                .rejetes(rejetes)
                .totalJours(totalJours)
                .totalDemandes((long) allRequests.size())
                .build();
    }

    public LeaveRequestDTO toDTO(LeaveRequest request) {
        return LeaveRequestDTO.builder()
                .id(request.getId())
                .employeeId(request.getEmployeeId())
                .employeeName(request.getEmployeeName())
                .type(request.getLeaveType())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .duration(request.getDuration())
                .reason(request.getReason())
                .status(request.getStatus())
                .hrComment(request.getHrComment())
                .createdAt(request.getCreatedAt())
                .approvedAt(request.getApprovedAt())
                .build();
    }

    @CacheEvict(value = { "leave-statistics", "leave-requests-by-employee" }, allEntries = true)
    public LeaveBalanceDTO resetEmployeeBalance(Long employeeId, Integer allocatedDays) {
        log.info("Resetting balance for employee {} with {} allocated days", employeeId, allocatedDays);

        // Validate employee exists
        employeeIntegrationService.getEmployeeById(employeeId);

        // Reset balance
        LeaveBalance balance = leaveBalanceService.resetEmployeeBalance(employeeId, allocatedDays);

        log.info("Balance reset successfully for employee {}", employeeId);
        return leaveBalanceService.getBalanceDTO(employeeId, balance.getYear());
    }
}
