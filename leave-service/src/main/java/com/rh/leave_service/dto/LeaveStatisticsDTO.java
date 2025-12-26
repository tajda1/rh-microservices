package com.rh.leave_service.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveStatisticsDTO {
    private Long enAttente;
    private Long approuves;
    private Long rejetes;
    private Long totalJours;
    private Long totalDemandes;
}
