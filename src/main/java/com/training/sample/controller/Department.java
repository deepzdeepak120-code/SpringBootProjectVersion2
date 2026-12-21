package com.training.sample.controller;


import com.training.sample.dto.DepartmentWithEmployeesDTO;
import com.training.sample.service.DepartmentService;
import com.training.sample.service.EmployeeService;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

// @Validated enables constraint checks on @PathVariable arguments.
@Validated
@RestController
public class Department {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private DepartmentService departmentService;

    @GetMapping("/departments/{id}/employees")
    public DepartmentWithEmployeesDTO getDepartmentWithEmployees(
            @PathVariable @Positive(message = "Department id must be a positive number") Long id) {
        return departmentService.getDepartmentWithEmployees(id);
    }

}
