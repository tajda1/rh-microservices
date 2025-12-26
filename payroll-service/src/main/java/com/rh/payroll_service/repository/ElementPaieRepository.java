package com.rh.payroll_service.repository;

import com.rh.payroll_service.model.ElementPaie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ElementPaieRepository extends JpaRepository<ElementPaie, Long> {
    
    List<ElementPaie> findByFichePaieId(Long fichePaieId);
    
    List<ElementPaie> findByFichePaieIdAndType(Long fichePaieId, ElementPaie.TypeElement type);
}
