package com.rh.leave_service.dto;

import com.rh.leave_service.enums.LeaveStatus;
import com.rh.leave_service.enums.LeaveType;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveRequestDTO {
    private Long id;
    private Long employeeId;
    private String employeeName;
    private LeaveType type;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer duration;
    private String reason;
    private LeaveStatus status;
    private String hrComment;
    private LocalDateTime createdAt;
    private LocalDateTime approvedAt;
}
