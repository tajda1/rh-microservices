package com.rh.leave_service.service;

import com.rh.leave_service.client.EmployeeClient;
import com.rh.leave_service.config.LeaveBusinessConfig;
import com.rh.leave_service.dto.EmployeeDTO;
import com.rh.leave_service.enums.LeaveStatus;
import com.rh.leave_service.enums.LeaveType;
import com.rh.leave_service.exception.EmployeeNotFoundException;
import com.rh.leave_service.exception.InsufficientLeaveBalanceException;
import com.rh.leave_service.exception.InvalidLeaveDatesException;
import com.rh.leave_service.model.LeaveBalance;
import com.rh.leave_service.model.LeaveRequest;
import com.rh.leave_service.repository.LeaveRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.Year;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveServiceTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private LeaveBalanceService leaveBalanceService;

    @Mock
    private EmployeeClient employeeClient;

    @Mock
    private LeaveBusinessConfig businessConfig;

    @InjectMocks
    private LeaveService leaveService;

    private LeaveRequest validLeaveRequest;
    private EmployeeDTO validEmployee;
    private LeaveBalance validBalance;

    @BeforeEach
    void setUp() {
        // Configuration par défaut
        when(businessConfig.getMinAdvanceDays()).thenReturn(1);
        when(businessConfig.getMaxConsecutiveDays()).thenReturn(30);
        when(businessConfig.isAllowWeekends()).thenReturn(true);
        when(businessConfig.getMaxPendingRequests()).thenReturn(5);

        // Employé valide
        validEmployee = new EmployeeDTO();
        validEmployee.setId(1L);
        validEmployee.setPrenom("Jean");
        validEmployee.setNom("Dupont");

        // Solde valide
        validBalance = new LeaveBalance();
        validBalance.setEmployeeId(1L);
        validBalance.setYear(Year.now().getValue());
        validBalance.setAllocatedDays(25);
        validBalance.setUsedDays(0);
        validBalance.setRemainingDays(25);

        // Demande valide
        validLeaveRequest = new LeaveRequest();
        validLeaveRequest.setEmployeeId(1L);
        validLeaveRequest.setLeaveType(LeaveType.CONGES_PAYES);
        validLeaveRequest.setStartDate(LocalDate.now().plusDays(7));
        validLeaveRequest.setEndDate(LocalDate.now().plusDays(11));
        validLeaveRequest.setReason("Vacances d'été");
    }

    @Test
    void createLeaveRequest_ValidRequest_ShouldSucceed() {
        // Given
        when(employeeClient.getEmployeeById(1L)).thenReturn(validEmployee);
        when(leaveRequestRepository.findOverlappingApprovedLeaves(any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(leaveBalanceService.getOrCreateBalance(1L, Year.now().getValue()))
                .thenReturn(validBalance);
        when(leaveRequestRepository.countByEmployeeIdAndStatus(1L, LeaveStatus.EN_ATTENTE))
                .thenReturn(0L);
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> {
                    LeaveRequest request = invocation.getArgument(0);
                    request.setId(1L);
                    return request;
                });

        // When
        LeaveRequest result = leaveService.createLeaveRequest(validLeaveRequest);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(LeaveStatus.EN_ATTENTE, result.getStatus());
        assertEquals("Jean Dupont", result.getEmployeeName());
        assertEquals(5, result.getDuration()); // 5 jours ouvrables

        verify(employeeClient).getEmployeeById(1L);
        verify(leaveRequestRepository).save(any(LeaveRequest.class));
    }

    @Test
    void createLeaveRequest_EmployeeNotFound_ShouldThrowException() {
        // Given
        when(employeeClient.getEmployeeById(1L)).thenReturn(null);

        // When & Then
        assertThrows(EmployeeNotFoundException.class, 
                () -> leaveService.createLeaveRequest(validLeaveRequest));
    }

    @Test
    void createLeaveRequest_StartDateInPast_ShouldThrowException() {
        // Given
        validLeaveRequest.setStartDate(LocalDate.now().minusDays(1));

        // When & Then
        assertThrows(InvalidLeaveDatesException.class, 
                () -> leaveService.createLeaveRequest(validLeaveRequest));
    }

    @Test
    void createLeaveRequest_EndDateBeforeStartDate_ShouldThrowException() {
        // Given
        validLeaveRequest.setStartDate(LocalDate.now().plusDays(10));
        validLeaveRequest.setEndDate(LocalDate.now().plusDays(5));

        // When & Then
        assertThrows(InvalidLeaveDatesException.class, 
                () -> leaveService.createLeaveRequest(validLeaveRequest));
    }

    @Test
    void createLeaveRequest_InsufficientBalance_ShouldThrowException() {
        // Given
        when(employeeClient.getEmployeeById(1L)).thenReturn(validEmployee);
        when(leaveRequestRepository.findOverlappingApprovedLeaves(any(), any(), any()))
                .thenReturn(Collections.emptyList());
        
        LeaveBalance insufficientBalance = new LeaveBalance();
        insufficientBalance.setRemainingDays(2); // Moins que les 5 jours demandés
        
        when(leaveBalanceService.getOrCreateBalance(1L, Year.now().getValue()))
                .thenReturn(insufficientBalance);
        when(leaveRequestRepository.countByEmployeeIdAndStatus(1L, LeaveStatus.EN_ATTENTE))
                .thenReturn(0L);

        // When & Then
        assertThrows(InsufficientLeaveBalanceException.class, 
                () -> leaveService.createLeaveRequest(validLeaveRequest));
    }

    @Test
    void createLeaveRequest_TooManyPendingRequests_ShouldThrowException() {
        // Given
        when(employeeClient.getEmployeeById(1L)).thenReturn(validEmployee);
        when(leaveRequestRepository.findOverlappingApprovedLeaves(any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(leaveBalanceService.getOrCreateBalance(1L, Year.now().getValue()))
                .thenReturn(validBalance);
        when(leaveRequestRepository.countByEmployeeIdAndStatus(1L, LeaveStatus.EN_ATTENTE))
                .thenReturn(5L); // Limite atteinte

        // When & Then
        assertThrows(IllegalStateException.class, 
                () -> leaveService.createLeaveRequest(validLeaveRequest));
    }

    @Test
    void approveLeaveRequest_ValidRequest_ShouldSucceed() {
        // Given
        LeaveRequest pendingRequest = new LeaveRequest();
        pendingRequest.setId(1L);
        pendingRequest.setEmployeeId(1L);
        pendingRequest.setStatus(LeaveStatus.EN_ATTENTE);
        pendingRequest.setDuration(5);
        pendingRequest.setLeaveType(LeaveType.CONGES_PAYES);

        when(leaveRequestRepository.findById(1L)).thenReturn(Optional.of(pendingRequest));
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        LeaveRequest result = leaveService.approveLeaveRequest(1L, "Approuvé par RH");

        // Then
        assertEquals(LeaveStatus.APPROUVE, result.getStatus());
        assertEquals("Approuvé par RH", result.getHrComment());
        assertNotNull(result.getApprovedAt());

        verify(leaveBalanceService).deductDays(1L, 5, LeaveType.CONGES_PAYES);
        verify(leaveRequestRepository).save(pendingRequest);
    }

    @Test
    void approveLeaveRequest_AlreadyApproved_ShouldThrowException() {
        // Given
        LeaveRequest approvedRequest = new LeaveRequest();
        approvedRequest.setId(1L);
        approvedRequest.setStatus(LeaveStatus.APPROUVE);

        when(leaveRequestRepository.findById(1L)).thenReturn(Optional.of(approvedRequest));

        // When & Then
        assertThrows(IllegalStateException.class, 
                () -> leaveService.approveLeaveRequest(1L, "Test"));
    }

    @Test
    void rejectLeaveRequest_ValidRequest_ShouldSucceed() {
        // Given
        LeaveRequest pendingRequest = new LeaveRequest();
        pendingRequest.setId(1L);
        pendingRequest.setStatus(LeaveStatus.EN_ATTENTE);

        when(leaveRequestRepository.findById(1L)).thenReturn(Optional.of(pendingRequest));
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        LeaveRequest result = leaveService.rejectLeaveRequest(1L, "Période trop chargée");

        // Then
        assertEquals(LeaveStatus.REJETE, result.getStatus());
        assertEquals("Période trop chargée", result.getHrComment());

        verify(leaveRequestRepository).save(pendingRequest);
    }

    @Test
    void rejectLeaveRequest_EmptyComment_ShouldThrowException() {
        // Given
        LeaveRequest pendingRequest = new LeaveRequest();
        pendingRequest.setId(1L);
        pendingRequest.setStatus(LeaveStatus.EN_ATTENTE);

        when(leaveRequestRepository.findById(1L)).thenReturn(Optional.of(pendingRequest));

        // When & Then
        assertThrows(IllegalArgumentException.class, 
                () -> leaveService.rejectLeaveRequest(1L, ""));
    }

    @Test
    void deleteLeaveRequest_ValidRequest_ShouldSucceed() {
        // Given
        LeaveRequest pendingRequest = new LeaveRequest();
        pendingRequest.setId(1L);
        pendingRequest.setStatus(LeaveStatus.EN_ATTENTE);

        when(leaveRequestRepository.findById(1L)).thenReturn(Optional.of(pendingRequest));

        // When
        leaveService.deleteLeaveRequest(1L);

        // Then
        verify(leaveRequestRepository).deleteById(1L);
    }

    @Test
    void deleteLeaveRequest_ApprovedRequest_ShouldThrowException() {
        // Given
        LeaveRequest approvedRequest = new LeaveRequest();
        approvedRequest.setId(1L);
        approvedRequest.setStatus(LeaveStatus.APPROUVE);

        when(leaveRequestRepository.findById(1L)).thenReturn(Optional.of(approvedRequest));

        // When & Then
        assertThrows(IllegalStateException.class, 
                () -> leaveService.deleteLeaveRequest(1L));
    }
}