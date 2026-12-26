package com.training.sample.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.training.sample.Entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByDepartmentId(Long departmentId);  

    Optional<Employee> findByEmail(String email);


   List<Employee> findByActiveOrderByIdAsc(Integer active);

    Page<Employee> findByActive(Integer active, Pageable pageable);

    Optional<Employee> findByIdAndActive(Long id, Integer active);

}
