package com.rh.department_service.controller;

import com.rh.department_service.dto.DepartmentDTO;
import com.rh.department_service.dto.EmployeeDTO;
import com.rh.department_service.model.Department;
import com.rh.department_service.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * REST controller exposing Department-related endpoints.
 *
 * Exposed paths:
 *  - POST   /api/departments
 *  - GET    /api/departments
 *  - GET    /api/departments/{id}
 *  - PUT    /api/departments/{id}
 *  - DELETE /api/departments/{id}
 *  - GET    /api/departments/{id}/employees
 *  - PUT    /api/departments/{id}/manager  (body: {"managerId": 123})
 *  - GET    /api/departments/statistics
 *  - GET    /api/departments/search?name=keyword
 */
@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @PostMapping
    public ResponseEntity<Department> create(@Valid @RequestBody Department department) {
        Department created = departmentService.create(department);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<DepartmentDTO>> list() {
        List<DepartmentDTO> departments = departmentService.findAll();
        return ResponseEntity.ok(departments);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartmentDTO> get(@PathVariable Long id) {
        DepartmentDTO dto = departmentService.findById(id);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Department> update(@PathVariable Long id, @Valid @RequestBody Department department) {
        Department updated = departmentService.update(id, department);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        departmentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Retrieve employees belonging to a department by delegating to Employee Service via Feign.
     */
    @GetMapping("/{id}/employees")
    public ResponseEntity<List<EmployeeDTO>> employees(@PathVariable Long id) {
        List<EmployeeDTO> employees = departmentService.getEmployeesInDepartment(id);
        return ResponseEntity.ok(employees);
    }

    /**
     * Assign a manager to the department. Expects JSON body like: { "managerId": 123 }
     */
    @PutMapping("/{id}/manager")
    public ResponseEntity<Department> assignManager(@PathVariable Long id, @RequestBody Map<String, Long> payload) {
        Long managerId = payload != null ? payload.get("managerId") : null;
        if (managerId == null) {
            return ResponseEntity.badRequest().build();
        }
        Department updated = departmentService.assignManager(id, managerId);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> statistics() {
        Map<String, Object> stats = departmentService.getStatistics();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/search")
    public ResponseEntity<List<DepartmentDTO>> searchByName(@RequestParam("name") String name) {
        List<DepartmentDTO> results = departmentService.searchByName(name);
        return ResponseEntity.ok(results);
    }

    // -----------------------
    // Exception handlers
    // -----------------------

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleConflict(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }
}
