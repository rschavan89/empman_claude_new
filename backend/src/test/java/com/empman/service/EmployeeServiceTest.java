package com.empman.service;

import com.empman.exception.EmployeeNotFoundException;
import com.empman.exception.InvalidEmployeeException;
import com.empman.model.Employee;
import com.empman.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeService Unit Tests")
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee testEmployee;

    @BeforeEach
    void setUp() {
        testEmployee = new Employee(
                "John Doe",
                "john@example.com",
                "Engineering",
                new BigDecimal("75000.00")
        );
        testEmployee.setId(1L);
    }

    // ==================== getAllEmployees ====================

    @Test
    @DisplayName("Should get all employees successfully")
    void testGetAllEmployees_Success() {
        // Arrange
        List<Employee> employees = Arrays.asList(testEmployee);
        when(employeeRepository.findAll()).thenReturn(employees);

        // Act
        List<Employee> result = employeeService.getAllEmployees();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testEmployee.getName(), result.get(0).getName());
        verify(employeeRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no employees exist")
    void testGetAllEmployees_Empty() {
        // Arrange
        when(employeeRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<Employee> result = employeeService.getAllEmployees();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== getEmployeeById ====================

    @Test
    @DisplayName("Should get employee by ID successfully")
    void testGetEmployeeById_Found() {
        // Arrange
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));

        // Act
        Employee result = employeeService.getEmployeeById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(testEmployee.getId(), result.getId());
        assertEquals(testEmployee.getName(), result.getName());
        verify(employeeRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw EmployeeNotFoundException when employee not found")
    void testGetEmployeeById_NotFound() {
        // Arrange
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(EmployeeNotFoundException.class, () ->
                employeeService.getEmployeeById(999L)
        );
        verify(employeeRepository, times(1)).findById(999L);
    }

    // ==================== createEmployee ====================

    @Test
    @DisplayName("Should create employee successfully with valid data")
    void testCreateEmployee_Success() {
        // Arrange
        Employee newEmployee = new Employee(
                "Jane Smith",
                "jane@example.com",
                "HR",
                new BigDecimal("65000.00")
        );
        Employee savedEmployee = new Employee(
                "Jane Smith",
                "jane@example.com",
                "HR",
                new BigDecimal("65000.00")
        );
        savedEmployee.setId(2L);

        when(employeeRepository.save(any(Employee.class))).thenReturn(savedEmployee);

        // Act
        Employee result = employeeService.createEmployee(newEmployee);

        // Assert
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Jane Smith", result.getName());
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    @DisplayName("Should throw InvalidEmployeeException when name is blank")
    void testCreateEmployee_BlankName() {
        // Arrange
        Employee invalidEmployee = new Employee(
                "",
                "test@example.com",
                "Engineering",
                new BigDecimal("50000.00")
        );

        // Act & Assert
        assertThrows(InvalidEmployeeException.class, () ->
                employeeService.createEmployee(invalidEmployee)
        );
        verify(employeeRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw InvalidEmployeeException when email is invalid")
    void testCreateEmployee_InvalidEmail() {
        // Arrange
        Employee invalidEmployee = new Employee(
                "John Doe",
                "invalid-email",
                "Engineering",
                new BigDecimal("50000.00")
        );

        // Act & Assert
        assertThrows(InvalidEmployeeException.class, () ->
                employeeService.createEmployee(invalidEmployee)
        );
        verify(employeeRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw InvalidEmployeeException when salary is negative")
    void testCreateEmployee_NegativeSalary() {
        // Arrange
        Employee invalidEmployee = new Employee(
                "John Doe",
                "john@example.com",
                "Engineering",
                new BigDecimal("-50000.00")
        );

        // Act & Assert
        assertThrows(InvalidEmployeeException.class, () ->
                employeeService.createEmployee(invalidEmployee)
        );
        verify(employeeRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw InvalidEmployeeException when employee is null")
    void testCreateEmployee_NullEmployee() {
        // Act & Assert
        assertThrows(InvalidEmployeeException.class, () ->
                employeeService.createEmployee(null)
        );
        verify(employeeRepository, never()).save(any());
    }

    // ==================== updateEmployee ====================

    @Test
    @DisplayName("Should update employee successfully")
    void testUpdateEmployee_Success() {
        // Arrange
        Employee updatedData = new Employee(
                "John Updated",
                "john.updated@example.com",
                "Management",
                new BigDecimal("85000.00")
        );
        testEmployee.setName("John Updated");
        testEmployee.setEmail("john.updated@example.com");
        testEmployee.setDepartment("Management");
        testEmployee.setSalary(new BigDecimal("85000.00"));

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(testEmployee);

        // Act
        Employee result = employeeService.updateEmployee(1L, updatedData);

        // Assert
        assertNotNull(result);
        assertEquals("John Updated", result.getName());
        verify(employeeRepository, times(1)).findById(1L);
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    @DisplayName("Should throw EmployeeNotFoundException when updating non-existent employee")
    void testUpdateEmployee_NotFound() {
        // Arrange
        Employee updatedData = new Employee(
                "John",
                "john@example.com",
                "Engineering",
                new BigDecimal("75000.00")
        );
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(EmployeeNotFoundException.class, () ->
                employeeService.updateEmployee(999L, updatedData)
        );
        verify(employeeRepository, never()).save(any());
    }

    // ==================== deleteEmployee ====================

    @Test
    @DisplayName("Should delete employee successfully")
    void testDeleteEmployee_Success() {
        // Arrange
        when(employeeRepository.existsById(1L)).thenReturn(true);

        // Act
        employeeService.deleteEmployee(1L);

        // Assert
        verify(employeeRepository, times(1)).existsById(1L);
        verify(employeeRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw EmployeeNotFoundException when deleting non-existent employee")
    void testDeleteEmployee_NotFound() {
        // Arrange
        when(employeeRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThrows(EmployeeNotFoundException.class, () ->
                employeeService.deleteEmployee(999L)
        );
        verify(employeeRepository, never()).deleteById(999L);
    }
}
