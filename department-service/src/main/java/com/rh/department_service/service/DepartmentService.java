package com.rh.department_service.service;

import com.rh.department_service.client.EmployeeClient;
import com.rh.department_service.dto.DepartmentDTO;
import com.rh.department_service.dto.EmployeeDTO;
import com.rh.department_service.model.Department;
import com.rh.department_service.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service layer for Department business logic.
 *
 * Responsibilities:
 *  - CRUD departments
 *  - Assign manager (by employeeId via Employee service)
 *  - List employees of a department (via Employee service)
 *  - Provide simple statistics
 *
 * Note: Feign calls to Employee service are tolerant to errors: in case of failure,
 * methods will return sensible defaults (empty lists / null manager) and will not crash the whole service.
 */
@Service
@Transactional
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeClient employeeClient;

    @Autowired
    public DepartmentService(DepartmentRepository departmentRepository, EmployeeClient employeeClient) {
        this.departmentRepository = departmentRepository;
        this.employeeClient = employeeClient;
    }

    // --- CRUD operations ---

    public Department create(Department department) {
        if (department.getCode() != null && departmentRepository.existsByCode(department.getCode())) {
            throw new IllegalArgumentException("Department with the same code already exists");
        }
        if (department.getName() != null && departmentRepository.existsByName(department.getName())) {
            throw new IllegalArgumentException("Department with the same name already exists");
        }
        return departmentRepository.save(department);
    }

    @Transactional(readOnly = true)
    public List<DepartmentDTO> findAll() {
        List<Department> departments = departmentRepository.findAll();
        return departments.stream().map(this::toDtoWithCountsAndManager).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DepartmentDTO findById(Long id) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Department not found with id: " + id));
        return toDtoWithCountsAndManager(dept);
    }

    public Department update(Long id, Department updated) {
        Department existing = departmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Department not found with id: " + id));

        if (updated.getCode() != null) existing.setCode(updated.getCode());
        if (updated.getName() != null) existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setBudget(updated.getBudget());
        existing.setManagerId(updated.getManagerId());
        if (updated.getStatus() != null) existing.setStatus(updated.getStatus());
        existing.setLocation(updated.getLocation());
        existing.setPhone(updated.getPhone());
        existing.setEmail(updated.getEmail());

        return departmentRepository.save(existing);
    }

    public void delete(Long id) {
        if (!departmentRepository.existsById(id)) {
            throw new NoSuchElementException("Department not found with id: " + id);
        }
        departmentRepository.deleteById(id);
    }

    // --- Business operations ---

    /**
     * Assign a manager to a department. The manager is an employee identified by employeeId in Employee service.
     *
     * @param departmentId the department id
     * @param managerId    the employee id to assign as manager
     * @return updated Department
     */
    public Department assignManager(Long departmentId, Long managerId) {
        Department dept = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new NoSuchElementException("Department not found with id: " + departmentId));

        // Verify employee exists in Employee service; if employee service is unreachable, throw a runtime exception.
        try {
            EmployeeDTO emp = employeeClient.getEmployeeById(managerId);
            if (emp == null || emp.getId() == null) {
                throw new NoSuchElementException("Employee (manager) not found in Employee service with id: " + managerId);
            }
        } catch (Exception ex) {
            // Surface a clear error for caller: manager assignment failed due to employee validation error
            throw new IllegalStateException("Unable to validate manager with Employee service: " + ex.getMessage(), ex);
        }

        dept.setManagerId(managerId);
        return departmentRepository.save(dept);
    }

    /**
     * Return employees for a department by delegating to Employee service.
     * If the Employee service call fails, returns an empty list.
     *
     * @param departmentId department id
     * @return list of EmployeeDTO
     */
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getEmployeesInDepartment(Long departmentId) {
        try {
            List<EmployeeDTO> employees = employeeClient.getEmployeesByDepartment(departmentId);
            return employees == null ? Collections.emptyList() : employees;
        } catch (Exception ex) {
            // Logging could be added here; return empty list as fallback
            return Collections.emptyList();
        }
    }

    /**
     * Simple statistics across departments and employees.
     *
     * @return map with statistics keys: totalDepartements, departementsActifs, departementsInactifs, employesTotal, budgetTotal
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // Get all departments
        List<Department> allDepartments = departmentRepository.findAll();
        long totalDepartments = allDepartments.size();
        stats.put("totalDepartements", totalDepartments);

        // Count active and inactive departments
        long departementsActifs = allDepartments.stream()
                .filter(d -> "Actif".equalsIgnoreCase(d.getStatus()))
                .count();
        stats.put("departementsActifs", departementsActifs);
        
        long departementsInactifs = allDepartments.stream()
                .filter(d -> "Inactif".equalsIgnoreCase(d.getStatus()))
                .count();
        stats.put("departementsInactifs", departementsInactifs);

        // Calculate total budget
        double budgetTotal = allDepartments.stream()
                .filter(d -> d.getBudget() != null)
                .mapToDouble(Department::getBudget)
                .sum();
        stats.put("budgetTotal", budgetTotal);

        // Attempt to compute total employees by calling employee service; fallback to 0 on failure
        try {
            List<EmployeeDTO> allEmployees = employeeClient.getAllEmployees();
            stats.put("employesTotal", allEmployees == null ? 0 : allEmployees.size());
        } catch (Exception ex) {
            stats.put("employesTotal", 0); // unknown due to remote failure
        }

        // departments with a manager
        long departmentsWithManager = departmentRepository.findDepartmentsWithManager().size();
        stats.put("departmentsWithManager", departmentsWithManager);

        // employees per department (counts) - compute lazily by calling employee service per department
        Map<Long, Integer> employeesPerDepartment = new HashMap<>();
        try {
            for (Department d : allDepartments) {
                try {
                    List<EmployeeDTO> list = employeeClient.getEmployeesByDepartment(d.getId());
                    employeesPerDepartment.put(d.getId(), list == null ? 0 : list.size());
                } catch (Exception inner) {
                    employeesPerDepartment.put(d.getId(), 0);
                }
            }
            stats.put("employeesPerDepartment", employeesPerDepartment);
        } catch (Exception ex) {
            // ignore and don't include detailed breakdown
        }

        return stats;
    }

    // --- Search / Helper methods ---

    @Transactional(readOnly = true)
    public Optional<Department> findByName(String name) {
        return departmentRepository.findByName(name);
    }

    @Transactional(readOnly = true)
    public List<DepartmentDTO> searchByName(String keyword) {
        List<Department> found = departmentRepository.findByNameContainingIgnoreCase(keyword);
        return found.stream().map(this::toDtoWithCountsAndManager).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DepartmentDTO> findDepartmentsWithManager() {
        return departmentRepository.findDepartmentsWithManager().stream()
                .map(this::toDtoWithCountsAndManager).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DepartmentDTO> findDepartmentsWithoutManager() {
        return departmentRepository.findDepartmentsWithoutManager().stream()
                .map(this::toDtoWithCountsAndManager).collect(Collectors.toList());
    }

    // --- Mapping helpers ---

    /**
     * Map Department entity to DepartmentDTO, enriching with manager details and employee count when possible.
     *
     * @param dept Department entity
     * @return DepartmentDTO
     */
    private DepartmentDTO toDtoWithCountsAndManager(Department dept) {
        DepartmentDTO dto = DepartmentDTO.builder()
                .id(dept.getId())
                .code(dept.getCode())
                .name(dept.getName())
                .description(dept.getDescription())
                .budget(dept.getBudget())
                .managerId(dept.getManagerId())
                .status(dept.getStatus())
                .location(dept.getLocation())
                .phone(dept.getPhone())
                .email(dept.getEmail())
                .createdAt(dept.getCreatedAt())
                .updatedAt(dept.getUpdatedAt())
                .build();

        // manager details
        if (dept.getManagerId() != null) {
            try {
                EmployeeDTO manager = employeeClient.getEmployeeById(dept.getManagerId());
                dto.setManager(manager);
                if (manager != null) {
                    dto.setManagerName(manager.getFullName());
                }
            } catch (Exception ex) {
                dto.setManager(null); // remote failure or manager not found
                dto.setManagerName(null);
            }
        } else {
            dto.setManager(null);
            dto.setManagerName(null);
        }

        // employee count
        try {
            List<EmployeeDTO> employees = employeeClient.getEmployeesByDepartment(dept.getId());
            dto.setEmployeeCount(employees == null ? 0 : employees.size());
        } catch (Exception ex) {
            dto.setEmployeeCount(0); // default to 0 on failure
        }

        return dto;
    }
}
