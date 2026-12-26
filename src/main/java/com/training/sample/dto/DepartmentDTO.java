package com.training.sample.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DepartmentDTO {

//    // Optional on create: the database generates the id when this is omitted.
//    @Positive(message = "Department id must be a positive number")
//    private Long id;

    @NotBlank(message = "Department name is required")
    @Size(min = 2, max = 100, message = "Department name must be between 2 and 100 characters")
    private String departmentName;

    @NotBlank(message = "Department location is required")
    @Size(min = 2, max = 100, message = "Department location must be between 2 and 100 characters")
    private String departmentLocation;
}
