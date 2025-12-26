package com.rh.leave_service.service;

import com.rh.leave_service.config.LeaveBusinessConfig;
import com.rh.leave_service.enums.LeaveStatus;
import com.rh.leave_service.exception.InvalidLeaveDatesException;
import com.rh.leave_service.model.LeaveRequest;
import com.rh.leave_service.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeaveValidationService {

    private final LeaveBusinessConfig businessConfig;
    private final LeaveRequestRepository leaveRequestRepository;

    /**
     * Valide toutes les règles métier pour une demande de congé
     */
    public void validateLeaveRequest(LeaveRequest request) {
        validateDates(request);
        validateAdvanceNotice(request);
        validateMaxConsecutiveDays(request);
        validateWeekends(request);
        validateHolidays(request);
        validateMaxPendingRequests(request);
    }

    /**
     * Valide les dates de base
     */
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

    /**
     * Valide le préavis minimum
     */
    private void validateAdvanceNotice(LeaveRequest request) {
        long daysInAdvance = ChronoUnit.DAYS.between(LocalDate.now(), request.getStartDate());
        if (daysInAdvance < businessConfig.getMinAdvanceDays()) {
            throw new InvalidLeaveDatesException(
                String.format("La demande doit être faite au moins %d jour(s) à l'avance", 
                businessConfig.getMinAdvanceDays())
            );
        }
    }

    /**
     * Valide la durée maximale de congés consécutifs
     */
    private void validateMaxConsecutiveDays(LeaveRequest request) {
        int duration = calculateBusinessDays(request.getStartDate(), request.getEndDate());
        if (duration > businessConfig.getMaxConsecutiveDays()) {
            throw new InvalidLeaveDatesException(
                String.format("Durée maximale de congés consécutifs: %d jours", 
                businessConfig.getMaxConsecutiveDays())
            );
        }
    }

    /**
     * Valide les congés le weekend si non autorisés
     */
    private void validateWeekends(LeaveRequest request) {
        if (!businessConfig.isAllowWeekends()) {
            LocalDate current = request.getStartDate();
            while (!current.isAfter(request.getEndDate())) {
                if (current.getDayOfWeek() == DayOfWeek.SATURDAY || 
                    current.getDayOfWeek() == DayOfWeek.SUNDAY) {
                    throw new InvalidLeaveDatesException("Les congés le weekend ne sont pas autorisés");
                }
                current = current.plusDays(1);
            }
        }
    }

    /**
     * Valide les congés les jours fériés si non autorisés
     */
    private void validateHolidays(LeaveRequest request) {
        if (!businessConfig.isAllowHolidays()) {
            List<LocalDate> holidays = getHolidays(request.getStartDate().getYear());
            LocalDate current = request.getStartDate();
            while (!current.isAfter(request.getEndDate())) {
                if (holidays.contains(current)) {
                    throw new InvalidLeaveDatesException(
                        String.format("Les congés le %s (jour férié) ne sont pas autorisés", current)
                    );
                }
                current = current.plusDays(1);
            }
        }
    }

    /**
     * Valide le nombre maximum de demandes en attente
     */
    private void validateMaxPendingRequests(LeaveRequest request) {
        long pendingCount = leaveRequestRepository.countByEmployeeIdAndStatus(
            request.getEmployeeId(), LeaveStatus.EN_ATTENTE
        );
        if (pendingCount >= businessConfig.getMaxPendingRequests()) {
            throw new IllegalStateException(
                String.format("Nombre maximum de demandes en attente atteint (%d)", 
                businessConfig.getMaxPendingRequests())
            );
        }
    }

    /**
     * Calcule le nombre de jours ouvrables entre deux dates
     */
    public int calculateBusinessDays(LocalDate startDate, LocalDate endDate) {
        if (businessConfig.isAllowWeekends()) {
            return (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
        } else {
            int duration = 0;
            LocalDate current = startDate;
            while (!current.isAfter(endDate)) {
                if (current.getDayOfWeek() != DayOfWeek.SATURDAY && 
                    current.getDayOfWeek() != DayOfWeek.SUNDAY) {
                    duration++;
                }
                current = current.plusDays(1);
            }
            return duration;
        }
    }

    /**
     * Retourne la liste des jours fériés pour une année donnée
     * TODO: Implémenter avec une source de données externe ou configurable
     */
    private List<LocalDate> getHolidays(int year) {
        // Jours fériés fixes français (exemple)
        return Arrays.asList(
            LocalDate.of(year, 1, 1),   // Nouvel An
            LocalDate.of(year, 5, 1),   // Fête du Travail
            LocalDate.of(year, 5, 8),   // Victoire 1945
            LocalDate.of(year, 7, 14),  // Fête Nationale
            LocalDate.of(year, 8, 15),  // Assomption
            LocalDate.of(year, 11, 1),  // Toussaint
            LocalDate.of(year, 11, 11), // Armistice
            LocalDate.of(year, 12, 25)  // Noël
            // TODO: Ajouter les jours fériés mobiles (Pâques, Ascension, etc.)
        );
    }
}