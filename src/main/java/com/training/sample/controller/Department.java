package com.training.sample.controller;


import com.training.sample.dto.DepartmentDTO;
import com.training.sample.dto.DepartmentWithEmployeesDTO;
import com.training.sample.service.DepartmentService;
import com.training.sample.service.EmployeeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

// @Validated enables constraint checks on @PathVariable arguments;
// @Valid on a @RequestBody triggers the DTO field constraints.
@Validated
@RestController
public class Department {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private DepartmentService departmentService;

    // POST /departments  Body: {"departmentName":"Engineering","departmentLocation":"Bangalore"}
    // -> 201 Created, Location: /departments/{id}, body = created department with generated id
    // -> 400 if the body fails validation, 409 if a department with that name already exists
    @PostMapping("/departments")
    public ResponseEntity<DepartmentDTO> createDepartment(@Valid @RequestBody DepartmentDTO departmentDTO) {
        DepartmentDTO created = departmentService.createDepartment(departmentDTO);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/departments/{id}/employees")
    public DepartmentWithEmployeesDTO getDepartmentWithEmployees(
            @PathVariable @Positive(message = "Department id must be a positive number") Long id) {
        return departmentService.getDepartmentWithEmployees(id);
    }

}
