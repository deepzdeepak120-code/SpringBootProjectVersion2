package com.training.sample.controller;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.training.sample.Entity.Employee;
import com.training.sample.dto.DepartmentDTO;
import com.training.sample.dto.EmployeeDTO;
import com.training.sample.service.DepartmentService;
import com.training.sample.service.EmployeeService;


// @Validated enables constraint checks on @RequestParam arguments;
// @Valid on a @RequestBody triggers the DTO field constraints.
@Validated
@RestController
public class EmployeemanagementController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private DepartmentService departmentService;


    @PostMapping("/employees")
    @ResponseStatus(HttpStatus.CREATED)
    public void createAnEmployees(@Valid @RequestBody EmployeeDTO request) {
        employeeService.createEmployee(request);
    }

    @PostMapping("/addDepartment")
    @ResponseStatus(HttpStatus.CREATED)
    public String addDepartment(@Valid @RequestBody DepartmentDTO departmentDTO) {
        departmentService.createDepartment(departmentDTO);
        return "department created successfullly";
    }

    @GetMapping("/employees")
    public Employee listEmployeesControllerMethod(
            @RequestParam
            @NotNull(message = "Employee id is required")
            @Positive(message = "Employee id must be a positive number") Long id) {
        return employeeService.listEmployeesWithDepartment(id);
    }

    @GetMapping("/getEmployeeById")
    public List<Employee> getEmployeesByDeparmentId(
            @RequestParam
            @NotNull(message = "Department id is required")
            @Positive(message = "Department id must be a positive number") Long id) {
        return employeeService.listEmployeeByDepartmentId(id);
    }


    @PutMapping("/employeeupdate")
    public Employee updateEmployee(
            @RequestParam
            @NotNull(message = "Employee id is required")
            @Positive(message = "Employee id must be a positive number") Long id,
            @Valid @RequestBody EmployeeDTO employeeDTO) {
        return employeeService.updateEmployee(id, employeeDTO);
    }

    @GetMapping("/employees/all")
    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    @PutMapping("/employees/deactivate")
    public ResponseEntity<String> deactivateEmployee(
            @RequestParam
            @NotNull(message = "Employee id is required")
            @Positive(message = "Employee id must be a positive number") Long id) {
        employeeService.deactivateEmployee(id);
        return ResponseEntity.ok("Employee deactivated successfully with id: " + id);
    }

}
