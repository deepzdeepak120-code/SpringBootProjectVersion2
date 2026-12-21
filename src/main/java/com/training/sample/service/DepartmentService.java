package com.training.sample.service;

import com.training.sample.Entity.Employee;
import com.training.sample.dto.DepartmentWithEmployeesDTO;
import com.training.sample.dto.EmployeeDTO;
import com.training.sample.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.training.sample.Entity.Department;
import com.training.sample.Repository.DepartmentRepository;
import com.training.sample.dto.DepartmentDTO;

import java.util.List;

@Service 
public class DepartmentService {




    private static final Logger logger =
            LoggerFactory.getLogger(DepartmentService.class);

    @Autowired
    private DepartmentRepository departmentRepository;

   public void createDepartment(DepartmentDTO departmentDTO) {     

    Department department = new Department();

     department.setId(departmentDTO.getId());
     department.setName(departmentDTO.getDepartmentName());
     department.setLocation(departmentDTO.getDepartmentLocation());  
     departmentRepository.save(department); 
       
}



    public DepartmentWithEmployeesDTO getDepartmentWithEmployees(Long departmentId){


        // 1. Fetch the Department first
        Department dept = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        logger.info("The DeparmentId is : {}",dept);
        logger.info("The DeparmentId is : {}",dept.getLocation());






        // 2. Pull its employees via @OneToMany and convert to EmployeeDTO
        List<EmployeeDTO> activeEmployees = dept.getEmployees().stream()
                .filter(emp -> emp.getActive() != null && emp.getActive() == 1)
                .map(emp -> {
                    EmployeeDTO dto = new EmployeeDTO();
                    dto.setFirstName(emp.getFirstName());
                    dto.setLastName(emp.getLastName());
                    dto.setEmail(emp.getEmail());
                    dto.setSalary(emp.getSalary());
//                    dto.setDepartmentId(dept.getId());
                    return dto;
                })
                .toList();

        // 3. Package both into the response DTO
        DepartmentWithEmployeesDTO response = new DepartmentWithEmployeesDTO();
        response.setId(dept.getId());
        response.setName(dept.getName());
        response.setLocation(dept.getLocation());
        response.setEmployees(activeEmployees);
        return response;

     }

    
}
