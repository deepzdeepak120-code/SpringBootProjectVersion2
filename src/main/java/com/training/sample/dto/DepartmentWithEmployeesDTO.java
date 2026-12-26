package com.training.sample.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DepartmentWithEmployeesDTO {

    private Long id;
    private String name;
    private String location;
    private List<EmployeeDTO> employees;
}
