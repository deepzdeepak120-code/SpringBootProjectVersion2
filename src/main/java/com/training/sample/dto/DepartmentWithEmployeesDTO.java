package com.training.sample.dto;

import java.util.List;

public class DepartmentWithEmployeesDTO {

    private Long id;
    private String name;
    private String location;
    private List<EmployeeDTO> employees;

    public Long getId() {
        return id; }
    public void setId(Long id) {
        this.id = id; }

    public String getName() {
        return name; }
    public void setName(String name) {
        this.name = name; }

    public String getLocation() {
        return location; }
    public void setLocation(String location) {
        this.location = location; }

    public List<EmployeeDTO> getEmployees() {
        return employees; }
    public void setEmployees(List<EmployeeDTO> employees) {
        this.employees = employees; }
}