package com.training.sample.controller;

import java.util.HashMap;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.data.web.PagedModel;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.training.sample.Entity.Employee;
import com.training.sample.config.OpenApiConfig;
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


    @Operation(tags = OpenApiConfig.TAG_EMPLOYEES, summary = "Create an employee",
            description = "The employee is attached to the department given by `departmentId`.")
    @ApiResponse(responseCode = "201", description = "Employee created (empty body)", content = @Content)
    @ApiResponse(responseCode = "400", description = "Validation failed (see `errors` map)", content = @Content)
    @ApiResponse(responseCode = "404", description = "Department not found", content = @Content)
    @PostMapping("/employees")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<EmployeeDTO> createAnEmployees(@Valid @RequestBody EmployeeDTO request) {
        EmployeeDTO employee = employeeService.createEmployee(request);

        return ResponseEntity.ok(employee);
    }

    @Operation(tags = OpenApiConfig.TAG_DEPARTMENTS, summary = "Create a department (plain-text reply)",
            description = "Variant of `POST /departments` that returns a confirmation string instead of the created department.")
    @ApiResponse(responseCode = "201", description = "Department created")
    @ApiResponse(responseCode = "400", description = "Validation failed (see `errors` map)", content = @Content)
    @ApiResponse(responseCode = "409", description = "A department with that name already exists", content = @Content)
    @PostMapping("/addDepartment")
    @ResponseStatus(HttpStatus.CREATED)
    public String addDepartment(@Valid @RequestBody DepartmentDTO departmentDTO) {
        departmentService.createDepartment(departmentDTO);
        return "department created successfullly";
    }

    @Operation(tags = OpenApiConfig.TAG_EMPLOYEES, summary = "Get one active employee by id",
            description = "The result is cached in Redis (cache `employees`).")
    @ApiResponse(responseCode = "200", description = "The employee, including its department")
    @ApiResponse(responseCode = "400", description = "Validation failed (see `errors` map)", content = @Content)
    @ApiResponse(responseCode = "500", description = "No active employee with that id (currently surfaces as a server error)", content = @Content)
    @GetMapping("/employees")
    public Employee listEmployeesControllerMethod(
            @RequestParam
            @NotNull(message = "Employee id is required")
            @Positive(message = "Employee id must be a positive number") Long id) {
        return employeeService.listEmployeesWithDepartment(id);
    }

    @Operation(tags = OpenApiConfig.TAG_EMPLOYEES, summary = "List employees of a department",
            description = "Despite the path name, `id` is a **department** id.")
    @ApiResponse(responseCode = "200", description = "Employees in the department")
    @ApiResponse(responseCode = "400", description = "Validation failed (see `errors` map)", content = @Content)
    @ApiResponse(responseCode = "500", description = "Department not found (currently surfaces as a server error)", content = @Content)
    @GetMapping("/getEmployeeById")
    public List<Employee> getEmployeesByDeparmentId(
            @RequestParam
            @NotNull(message = "Department id is required")
            @Positive(message = "Department id must be a positive number") Long id) {
        return employeeService.listEmployeeByDepartmentId(id);
    }


    @Operation(tags = OpenApiConfig.TAG_EMPLOYEES, summary = "Update an employee",
            description = "Replaces all editable fields and refreshes the Redis cache entry.")
    @ApiResponse(responseCode = "200", description = "The updated employee")
    @ApiResponse(responseCode = "400", description = "Validation failed (see `errors` map)", content = @Content)
    @ApiResponse(responseCode = "404", description = "Department not found", content = @Content)
    @ApiResponse(responseCode = "500", description = "Employee not found (currently surfaces as a server error)", content = @Content)
    @PutMapping("/employeeupdate")
    public Employee updateEmployee(
            @RequestParam
            @NotNull(message = "Employee id is required")
            @Positive(message = "Employee id must be a positive number") Long id,
            @Valid @RequestBody EmployeeDTO employeeDTO) {
        return employeeService.updateEmployee(id, employeeDTO);
    }

    @Operation(tags = OpenApiConfig.TAG_EMPLOYEES, summary = "List active employees, 5 per page",
            description = "Ordered by id ascending. The page size is fixed at 5. `content` holds the employees; "
                    + "`page` holds `size`, `number`, `totalElements` and `totalPages`.")
    @ApiResponse(responseCode = "200", description = "One page of active employees (empty `content` past the last page)")
    @ApiResponse(responseCode = "400", description = "Validation failed (see `errors` map)", content = @Content)
    @GetMapping("/employees/all")
    public PagedModel<Employee> getAllEmployees(
            @Parameter(description = "Zero-based page number: 0 is the first page", example = "0")
            @RequestParam(defaultValue = "0")
            @PositiveOrZero(message = "Page must be 0 or greater") Integer page) {
        return new PagedModel<>(employeeService.getAllEmployees(page));
    }

    @Operation(tags = OpenApiConfig.TAG_EMPLOYEES, summary = "Deactivate (soft-delete) an employee",
            description = "Sets `active = 0` and evicts the employee from the Redis cache.")
    @ApiResponse(responseCode = "200", description = "Confirmation message")
    @ApiResponse(responseCode = "400", description = "Validation failed (see `errors` map)", content = @Content)
    @ApiResponse(responseCode = "404", description = "Employee not found", content = @Content)
    @PutMapping("/employees/deactivate")
    public ResponseEntity<String> deactivateEmployee(
            @RequestParam
            @NotNull(message = "Employee id is required")
            @Positive(message = "Employee id must be a positive number") Long id) {
        employeeService.deactivateEmployee(id);



        return ResponseEntity.ok("Employee deactivated successfully with id: " + id);
    }

}
