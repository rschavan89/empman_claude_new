package com.empman.repository;

import com.empman.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Employee entity.
 * Provides CRUD operations and custom queries for employees.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    // JpaRepository already provides:
    // - findAll() - Get all employees
    // - findById(id) - Get employee by ID
    // - save(employee) - Create or update employee
    // - deleteById(id) - Delete employee by ID
    // - delete(employee) - Delete employee
    // - existsById(id) - Check if employee exists

    // Custom queries can be added here if needed
}
