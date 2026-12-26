package com.training.sample.service;


import com.training.sample.exception.DuplicateResourceException;
import com.training.sample.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.training.sample.Entity.Department;
import com.training.sample.Entity.Employee;
import com.training.sample.Repository.DepartmentRepository;
import com.training.sample.Repository.EmployeeRepository;
import com.training.sample.dto.EmployeeDTO;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class EmployeeService {
    private static final Logger logger =
            LoggerFactory.getLogger(EmployeeService.class);

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;


    public EmployeeDTO createEmployee(EmployeeDTO request) {

        Employee employee = new Employee();
        logger.info("Employee Details: {}", employee);

        System.out.println("Employee Details"+ employee);

        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setSalary(request.getSalary());


        Department department = departmentRepository
                .findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found "+request.getDepartmentId()));

        logger.info("Department Details: {}", department);


        employee.setDepartment(department);


        if (employeeRepository.findByEmail(request.getEmail()).isPresent()){

       throw new DuplicateResourceException("Employee already exists with email: " + request.getEmail());

        }

        Employee savedEmp = employeeRepository.save(employee);

        EmployeeDTO dto = toDto(savedEmp);

        return dto;
    }

    public EmployeeDTO toDto(Employee employee){


        EmployeeDTO ResponseofCreatedEmp = new EmployeeDTO();
        ResponseofCreatedEmp.setFirstName(employee.getFirstName());
        ResponseofCreatedEmp.setLastName(employee.getLastName());
        ResponseofCreatedEmp.setEmail(employee.getEmail());
        ResponseofCreatedEmp.setSalary(employee.getSalary());


        return ResponseofCreatedEmp;


    }



    @Cacheable(cacheNames = "employees", key = "#id")
    public Employee listEmployeesWithDepartment(Long id) {
         logger.info("CACHE MISS -> loading employee {} from DB", id);
        Employee emp = employeeRepository.findByIdAndActive(id,1).orElseThrow(() -> new RuntimeException("The Employee id  is not found id" + id));
        return emp;
    }




    public List<Employee> listEmployeeByDepartmentId(Long id) {
        Department byId = departmentRepository.findById(id).orElseThrow(() -> new RuntimeException("The department is not found for this ID" + id));
        List<Employee> listofEmployess = employeeRepository.findByDepartmentId(id);
        return listofEmployess;
    }

    // 1. Update Redis cache automatically whenever an employee is updated
    @CachePut(cacheNames = "employees", key = "#id")
    public Employee updateEmployee(Long id, EmployeeDTO request) {

        logger.info("Step 1: Updating Employee ID: {}", id);

        Employee Updatedemp = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + id));

        logger.info("Step 2: Employee found: {}", Updatedemp);

        logger.info("Step 3: Department ID: {}", request.getDepartmentId());

        Department department = departmentRepository
                .findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        logger.info("Step 4: Department found: {}", department);

        Updatedemp.setFirstName(request.getFirstName());
        Updatedemp.setLastName(request.getLastName());
        Updatedemp.setEmail(request.getEmail());
        Updatedemp.setSalary(request.getSalary());
        Updatedemp.setDepartment(department);

        logger.info("Step 5: Saving updated employee");

         Employee updateedEmployee = employeeRepository.save(Updatedemp);

        logger.info("Step 6: Employee updated successfully");

        return updateedEmployee;
    }


    // 2. Remove the employee from Redis cache when soft-deleted (active = 0)
    @CacheEvict(cacheNames = "employees", key = "#id")
    public void deactivateEmployee(Long id){
        Employee Updatemp = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
        Updatemp.setActive(0);
        logger.info("The emmployee need to be deleted {}",Updatemp.getId());
        employeeRepository.save(Updatemp);
    }

    public static final int EMPLOYEE_PAGE_SIZE = 5;

    // page is zero-based: 0 = first 5 active employees, 1 = next 5, ...
    public Page<Employee> getAllEmployees(int page) {
        Pageable pageable = PageRequest.of(page, EMPLOYEE_PAGE_SIZE, Sort.by("id").ascending());
        return employeeRepository.findByActive(1, pageable);
    }

}