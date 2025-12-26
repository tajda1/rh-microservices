package com.rh.leave_service.service;

import com.rh.leave_service.dto.LeaveBalanceDTO;
import com.rh.leave_service.enums.LeaveType;
import com.rh.leave_service.model.LeaveBalance;
import com.rh.leave_service.repository.LeaveBalanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
@RequiredArgsConstructor
public class LeaveBalanceService {

    private final LeaveBalanceRepository leaveBalanceRepository;

    public LeaveBalance getOrCreateBalance(Long employeeId, Integer year) {
        return leaveBalanceRepository.findByEmployeeIdAndYear(employeeId, year)
                .orElseGet(() -> createNewBalance(employeeId, year));
    }

    private LeaveBalance createNewBalance(Long employeeId, Integer year) {
        LeaveBalance balance = LeaveBalance.builder()
                .employeeId(employeeId)
                .year(year)
                .allocatedDays(25)
                .usedDays(0)
                .build();
        return leaveBalanceRepository.save(balance);
    }

    public void deductDays(Long employeeId, Integer days, LeaveType leaveType) {
        Integer currentYear = Year.now().getValue();
        LeaveBalance balance = getOrCreateBalance(employeeId, currentYear);

        balance.setUsedDays(balance.getUsedDays() + days);
        
        // Update breakdown by type
        switch (leaveType) {
            case CONGES_PAYES -> balance.setCongesPayesUsed(balance.getCongesPayesUsed() + days);
            case CONGE_MALADIE -> balance.setCongeMaladieUsed(balance.getCongeMaladieUsed() + days);
            case CONGE_MATERNITE -> balance.setCongeMaterniteUsed(balance.getCongeMaterniteUsed() + days);
            case CONGE_PATERNITE -> balance.setCongePaterniteUsed(balance.getCongePaterniteUsed() + days);
            case CONGE_PERSONNEL -> balance.setCongePersonnelUsed(balance.getCongePersonnelUsed() + days);
            case FORMATION -> balance.setFormationUsed(balance.getFormationUsed() + days);
        }

        leaveBalanceRepository.save(balance);
    }

    public LeaveBalanceDTO getBalanceDTO(Long employeeId, Integer year) {
        LeaveBalance balance = getOrCreateBalance(employeeId, year);
        
        Map<String, Integer> breakdown = new HashMap<>();
        breakdown.put("congesPayes", balance.getCongesPayesUsed());
        breakdown.put("congeMaladie", balance.getCongeMaladieUsed());
        breakdown.put("congeMaternite", balance.getCongeMaterniteUsed());
        breakdown.put("congePaternite", balance.getCongePaterniteUsed());
        breakdown.put("congePersonnel", balance.getCongePersonnelUsed());
        breakdown.put("formation", balance.getFormationUsed());

        return LeaveBalanceDTO.builder()
                .id(balance.getId())
                .employeeId(balance.getEmployeeId())
                .year(balance.getYear())
                .allocatedDays(balance.getAllocatedDays())
                .usedDays(balance.getUsedDays())
                .remainingDays(balance.getRemainingDays())
                .breakdown(breakdown)
                .build();
    }

    public List<LeaveBalance> getBalanceHistory(Long employeeId) {
        return leaveBalanceRepository.findByEmployeeIdOrderByYearDesc(employeeId);
    }

    public LeaveBalance resetEmployeeBalance(Long employeeId, Integer newAllocatedDays) {
        Integer currentYear = Year.now().getValue();
        LeaveBalance balance = getOrCreateBalance(employeeId, currentYear);
        
        // Reset all values
        balance.setAllocatedDays(newAllocatedDays);
        balance.setUsedDays(0);
        balance.setCongesPayesUsed(0);
        balance.setCongeMaladieUsed(0);
        balance.setCongeMaterniteUsed(0);
        balance.setCongePaterniteUsed(0);
        balance.setCongePersonnelUsed(0);
        balance.setFormationUsed(0);
        
        return leaveBalanceRepository.save(balance);
    }
}
