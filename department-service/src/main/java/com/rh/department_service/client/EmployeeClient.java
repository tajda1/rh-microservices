package com.rh.department_service.client;

import com.rh.department_service.dto.EmployeeDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * Feign client for communicating with the Employee Service.
 *
 * Note:
 * - The Employee service is expected to expose endpoints under "/api/employees".
 * - Adjust the mappings if the Employee service uses different paths or query parameters.
 */
@FeignClient(name = "employee-service", path = "/api/employees")
public interface EmployeeClient {

    /**
     * Retrieve the list of employees that belong to the given department.
     * Expected Employee service endpoint: GET /api/employees/department/{departmentId}
     *
     * @param departmentId the department id
     * @return list of EmployeeDTO
     */
    @GetMapping("/department/{departmentId}")
    List<EmployeeDTO> getEmployeesByDepartment(@PathVariable("departmentId") Long departmentId);

    /**
     * Retrieve a single employee by id.
     * Expected Employee service endpoint: GET /api/employees/{id}
     *
     * @param id employee id
     * @return EmployeeDTO
     */
    @GetMapping("/{id}")
    EmployeeDTO getEmployeeById(@PathVariable("id") Long id);

    /**
     * Retrieve all employees.
     * Expected Employee service endpoint: GET /api/employees
     *
     * @return list of EmployeeDTO
     */
    @GetMapping
    List<EmployeeDTO> getAllEmployees();
}
