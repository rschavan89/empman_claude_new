package com.empman.exception;

/**
 * Exception thrown when an employee is not found by ID.
 */
public class EmployeeNotFoundException extends RuntimeException {

    private Long employeeId;

    public EmployeeNotFoundException(Long employeeId) {
        super("Employee not found with id: " + employeeId);
        this.employeeId = employeeId;
    }

    public EmployeeNotFoundException(String message) {
        super(message);
    }

    public Long getEmployeeId() {
        return employeeId;
    }
}
