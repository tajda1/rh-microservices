package com.rh.employee_service.controller;

import com.rh.employee_service.model.Employee;
import com.rh.employee_service.service.EmployeeService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @GetMapping
    public List<Employee> all() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Employee get(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public Employee create(@RequestBody Employee e) {
        return service.save(e);
    }

    @PutMapping("/{id}")
    public Employee update(@PathVariable Long id, @RequestBody Employee e) {
        e.setId(id);
        return service.save(e);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/department/{departmentId}")
    public List<Employee> byDepartment(@PathVariable Long departmentId) {
        return service.getByDepartmentId(departmentId);
    }

    @GetMapping("/search")
    public List<Employee> search(@RequestParam(name = "q", required = false) String q) {
        return service.search(q);
    }

    @GetMapping("/statut/{statut}")
    public List<Employee> byStatut(@PathVariable String statut) {
        return service.getByStatut(statut);
    }
}
