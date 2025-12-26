package com.rh.department_service.repository;

import com.rh.department_service.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    // Rechercher un département par nom
    Optional<Department> findByName(String name);

    // Rechercher les départements par manager
    List<Department> findByManagerId(Long managerId);

    // Vérifier si un département existe par nom
    boolean existsByName(String name);

    // Vérifier si un département existe par code
    boolean existsByCode(String code);

    // Rechercher un département par code
    Optional<Department> findByCode(String code);

    // Rechercher les départements contenant un mot clé dans le nom
    List<Department> findByNameContainingIgnoreCase(String keyword);

    // Compter les départements par manager
    @Query("SELECT COUNT(d) FROM Department d WHERE d.managerId = :managerId")
    long countByManagerId(@Param("managerId") Long managerId);

    // Récupérer tous les départements avec leur manager id non null
    @Query("SELECT d FROM Department d WHERE d.managerId IS NOT NULL")
    List<Department> findDepartmentsWithManager();

    // Récupérer tous les départements sans manager
    @Query("SELECT d FROM Department d WHERE d.managerId IS NULL")
    List<Department> findDepartmentsWithoutManager();
}
