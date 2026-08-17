package com.empman.service;

import com.empman.exception.EmployeeNotFoundException;
import com.empman.exception.InvalidEmployeeException;
import com.empman.model.Employee;
import com.empman.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for Employee operations.
 * Handles business logic, validation, and database transactions.
 */
@Service
@Transactional
public class EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * Get all employees from the database.
     *
     * @return List of all employees
     */
    @Transactional(readOnly = true)
    public List<Employee> getAllEmployees() {
        logger.info("Fetching all employees");
        List<Employee> employees = employeeRepository.findAll();
        logger.info("Found {} employees", employees.size());
        return employees;
    }

    /**
     * Get employee by ID.
     *
     * @param id the employee ID
     * @return the employee
     * @throws EmployeeNotFoundException if employee not found
     */
    @Transactional(readOnly = true)
    public Employee getEmployeeById(Long id) {
        logger.info("Fetching employee with id: {}", id);
        return employeeRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Employee not found with id: {}", id);
                    return new EmployeeNotFoundException(id);
                });
    }

    /**
     * Create a new employee.
     *
     * @param employee the employee to create
     * @return the created employee
     * @throws InvalidEmployeeException if employee data is invalid
     */
    public Employee createEmployee(Employee employee) {
        logger.info("Creating new employee: {}", employee.getName());

        // Validate employee
        validateEmployee(employee);

        Employee savedEmployee = employeeRepository.save(employee);
        logger.info("Employee created successfully with id: {}", savedEmployee.getId());
        return savedEmployee;
    }

    /**
     * Update an existing employee.
     *
     * @param id the employee ID
     * @param employeeDetails the updated employee details
     * @return the updated employee
     * @throws EmployeeNotFoundException if employee not found
     * @throws InvalidEmployeeException if employee data is invalid
     */
    public Employee updateEmployee(Long id, Employee employeeDetails) {
        logger.info("Updating employee with id: {}", id);

        // Fetch existing employee
        Employee employee = getEmployeeById(id);

        // Validate new data
        validateEmployee(employeeDetails);

        // Update fields
        employee.setName(employeeDetails.getName());
        employee.setEmail(employeeDetails.getEmail());
        employee.setDepartment(employeeDetails.getDepartment());
        employee.setSalary(employeeDetails.getSalary());

        Employee updatedEmployee = employeeRepository.save(employee);
        logger.info("Employee updated successfully with id: {}", updatedEmployee.getId());
        return updatedEmployee;
    }

    /**
     * Delete an employee by ID.
     *
     * @param id the employee ID
     * @throws EmployeeNotFoundException if employee not found
     */
    public void deleteEmployee(Long id) {
        logger.info("Deleting employee with id: {}", id);

        // Check if employee exists
        if (!employeeRepository.existsById(id)) {
            logger.warn("Employee not found with id: {}", id);
            throw new EmployeeNotFoundException(id);
        }

        employeeRepository.deleteById(id);
        logger.info("Employee deleted successfully with id: {}", id);
    }

    /**
     * Validate employee data.
     *
     * @param employee the employee to validate
     * @throws InvalidEmployeeException if validation fails
     */
    private void validateEmployee(Employee employee) {
        if (employee == null) {
            throw new InvalidEmployeeException("Employee cannot be null");
        }

        if (employee.getName() == null || employee.getName().isBlank()) {
            throw new InvalidEmployeeException("Employee name is required");
        }

        if (employee.getEmail() == null || employee.getEmail().isBlank()) {
            throw new InvalidEmployeeException("Employee email is required");
        }

        // Basic email validation
        if (!employee.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new InvalidEmployeeException("Invalid email format");
        }

        if (employee.getDepartment() == null || employee.getDepartment().isBlank()) {
            throw new InvalidEmployeeException("Employee department is required");
        }

        if (employee.getSalary() == null) {
            throw new InvalidEmployeeException("Employee salary is required");
        }

        if (employee.getSalary().signum() <= 0) {
            throw new InvalidEmployeeException("Employee salary must be greater than 0");
        }
    }
}
