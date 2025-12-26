package com.rh.leave_service.controller;

import com.rh.leave_service.dto.EmployeeDTO;
import com.rh.leave_service.service.EmployeeCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Contrôleur pour monitorer l'état du cache
 */
@RestController
@RequestMapping("/api/cache")
@RequiredArgsConstructor
@Slf4j
public class CacheMonitoringController {

    private final CacheManager cacheManager;
    private final EmployeeCacheService employeeCacheService;

    /**
     * Liste tous les caches disponibles
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllCaches() {
        Map<String, Object> result = new HashMap<>();
        Collection<String> cacheNames = cacheManager.getCacheNames();
        
        result.put("totalCaches", cacheNames.size());
        result.put("cacheNames", cacheNames);
        
        return ResponseEntity.ok(result);
    }

    /**
     * Obtenir les statistiques d'un cache spécifique
     */
    @GetMapping("/{cacheName}")
    public ResponseEntity<Map<String, Object>> getCacheStats(@PathVariable String cacheName) {
        Cache cache = cacheManager.getCache(cacheName);
        
        if (cache == null) {
            return ResponseEntity.notFound().build();
        }
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("name", cacheName);
        stats.put("nativeCache", cache.getNativeCache().getClass().getSimpleName());
        
        // Pour Caffeine, on peut obtenir des stats détaillées
        if (cache.getNativeCache() instanceof com.github.benmanes.caffeine.cache.Cache) {
            com.github.benmanes.caffeine.cache.Cache<?, ?> caffeineCache = 
                (com.github.benmanes.caffeine.cache.Cache<?, ?>) cache.getNativeCache();
            
            stats.put("estimatedSize", caffeineCache.estimatedSize());
            
            // Stats si disponibles
            if (caffeineCache.policy().eviction().isPresent()) {
                stats.put("maximumSize", caffeineCache.policy().eviction().get().getMaximum());
            }
        }
        
        return ResponseEntity.ok(stats);
    }

    /**
     * Vérifier si un employé est en cache
     */
    @GetMapping("/employees/{employeeId}")
    public ResponseEntity<Map<String, Object>> checkEmployeeCache(@PathVariable Long employeeId) {
        Map<String, Object> result = new HashMap<>();
        
        Optional<EmployeeDTO> cachedEmployee = employeeCacheService.getCachedEmployee(employeeId);
        
        result.put("employeeId", employeeId);
        result.put("isCached", cachedEmployee.isPresent());
        
        if (cachedEmployee.isPresent()) {
            EmployeeDTO employee = cachedEmployee.get();
            result.put("cachedData", Map.of(
                "id", employee.getId(),
                "prenom", employee.getPrenom(),
                "nom", employee.getNom(),
                "email", employee.getEmail() != null ? employee.getEmail() : "N/A"
            ));
            result.put("message", "Données en cache disponibles pour le fallback");
        } else {
            result.put("message", "Aucune donnée en cache - utilisera le fallback générique");
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * Vider un cache spécifique
     */
    @DeleteMapping("/{cacheName}")
    public ResponseEntity<Map<String, String>> clearCache(@PathVariable String cacheName) {
        Cache cache = cacheManager.getCache(cacheName);
        
        if (cache == null) {
            return ResponseEntity.notFound().build();
        }
        
        cache.clear();
        log.info("Cache {} cleared", cacheName);
        
        return ResponseEntity.ok(Map.of(
            "message", "Cache cleared successfully",
            "cacheName", cacheName
        ));
    }

    /**
     * Vider tous les caches
     */
    @DeleteMapping
    public ResponseEntity<Map<String, Object>> clearAllCaches() {
        Collection<String> cacheNames = cacheManager.getCacheNames();
        
        cacheNames.forEach(cacheName -> {
            Cache cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.clear();
            }
        });
        
        log.info("All caches cleared");
        
        return ResponseEntity.ok(Map.of(
            "message", "All caches cleared successfully",
            "clearedCaches", cacheNames
        ));
    }
}
