package com.rh.leave_service.service;

import com.rh.leave_service.dto.EmployeeDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Service de cache pour les employés
 * Stocke le dernier état connu de chaque employé pour utilisation en fallback
 */
@Service
@Slf4j
public class EmployeeCacheService {

    /**
     * Met en cache les données d'un employé
     * Appelé après chaque récupération réussie
     */
    @CachePut(value = "employees", key = "#employee.id")
    public EmployeeDTO cacheEmployee(EmployeeDTO employee) {
        log.debug("Caching employee data for ID: {}", employee.getId());
        return employee;
    }

    /**
     * Récupère un employé depuis le cache
     * Retourne Optional.empty() si non trouvé
     */
    @Cacheable(value = "employees", key = "#employeeId", unless = "#result == null")
    public Optional<EmployeeDTO> getCachedEmployee(Long employeeId) {
        log.debug("Attempting to retrieve cached employee for ID: {}", employeeId);
        // Cette méthode retourne null si l'employé n'est pas en cache
        // Spring Cache intercepte et retourne la valeur cachée si elle existe
        return Optional.empty();
    }

    /**
     * Vérifie si un employé est en cache
     */
    public boolean isEmployeeCached(Long employeeId) {
        return getCachedEmployee(employeeId).isPresent();
    }
}
