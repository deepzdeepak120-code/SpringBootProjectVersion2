package com.training.sample.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.training.sample.Entity.Department;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    // Department.name is unique in the DB; used to return a clean 409 instead of a DB constraint error.
    boolean existsByNameIgnoreCase(String name);
}
