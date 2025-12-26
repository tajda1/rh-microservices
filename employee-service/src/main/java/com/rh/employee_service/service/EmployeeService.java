package com.rh.employee_service.service;

import com.rh.employee_service.model.Employee;
import com.rh.employee_service.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmployeeService {
    private final EmployeeRepository repo;

    public EmployeeService(EmployeeRepository repo) {
        this.repo = repo;
    }

    public List<Employee> getAll() { return repo.findAll(); }

    public Employee getById(Long id) { return repo.findById(id).orElseThrow(); }

    public Employee save(Employee e) { return repo.save(e); }

    public void delete(Long id) { repo.deleteById(id); }

    // Retrieve employees by department id
    public List<Employee> getByDepartmentId(Long departmentId) {
        return repo.findByDepartmentId(departmentId);
    }

    public List<Employee> search(String query) {
        String q = query == null ? "" : query;
        return repo.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCaseOrMatriculeContainingIgnoreCase(
                q, q, q, q, q
        );
    }

    public List<Employee> getByStatut(String statut) {
        return repo.findByStatut(statut);
    }
}
