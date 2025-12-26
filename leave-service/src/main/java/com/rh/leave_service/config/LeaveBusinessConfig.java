package com.rh.leave_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "leave.business")
@Data
public class LeaveBusinessConfig {
    
    /**
     * Nombre maximum de jours consécutifs de congés
     */
    private int maxConsecutiveDays = 30;
    
    /**
     * Nombre minimum de jours d'avance pour une demande
     */
    private int minAdvanceDays = 1;
    
    /**
     * Autoriser les congés le weekend
     */
    private boolean allowWeekends = true;
    
    /**
     * Autoriser les congés les jours fériés
     */
    private boolean allowHolidays = false;
    
    /**
     * Nombre maximum de demandes en attente par employé
     */
    private int maxPendingRequests = 5;
    
    /**
     * Pourcentage maximum d'employés en congé simultanément
     */
    private double maxSimultaneousLeavePercentage = 30.0;
}