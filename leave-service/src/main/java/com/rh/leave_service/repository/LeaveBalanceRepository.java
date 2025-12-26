package com.rh.leave_service.repository;

import com.rh.leave_service.model.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {

    Optional<LeaveBalance> findByEmployeeIdAndYear(Long employeeId, Integer year);

    List<LeaveBalance> findByEmployeeIdOrderByYearDesc(Long employeeId);

    boolean existsByEmployeeIdAndYear(Long employeeId, Integer year);
}
