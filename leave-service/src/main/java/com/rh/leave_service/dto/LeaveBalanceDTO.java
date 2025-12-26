package com.rh.leave_service.dto;

import lombok.*;

import java.util.HashMap;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveBalanceDTO {
    private Long id;
    private Long employeeId;
    private String employeeName;
    private Integer year;
    private Integer allocatedDays;
    private Integer usedDays;
    private Integer remainingDays;
    
    @Builder.Default
    private Map<String, Integer> breakdown = new HashMap<>();
}
