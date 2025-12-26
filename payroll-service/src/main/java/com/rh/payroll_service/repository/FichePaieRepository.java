package com.rh.payroll_service.repository;

import com.rh.payroll_service.model.FichePaie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FichePaieRepository extends JpaRepository<FichePaie, Long> {
    
    List<FichePaie> findByEmployeId(Long employeId);
    
    List<FichePaie> findByMoisAndAnnee(Integer mois, Integer annee);
    
    Optional<FichePaie> findByEmployeIdAndMoisAndAnnee(Long employeId, Integer mois, Integer annee);
    
    List<FichePaie> findByStatut(FichePaie.StatutPaie statut);
    
    List<FichePaie> findByEmployeIdOrderByAnneeDescMoisDesc(Long employeId);
}
