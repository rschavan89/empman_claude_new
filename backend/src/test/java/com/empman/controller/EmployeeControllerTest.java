package com.empman.controller;

import com.empman.model.Employee;
import com.empman.service.EmployeeService;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.math.BigDecimal;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("EmployeeController API Tests")
class EmployeeControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.basePath = "/api/employees";
    }

    // ==================== GET /api/employees ====================

    @Test
    @DisplayName("Should get all employees and return 200")
    void testGetAllEmployees_Success() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get()
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("$", notNullValue())
            .body("$", instanceOf(java.util.List.class));
    }

    // ==================== POST /api/employees ====================

    @Test
    @DisplayName("Should create employee and return 201")
    void testCreateEmployee_Success() {
        String requestBody = """
                {
                    "name": "Alice Johnson",
                    "email": "alice@example.com",
                    "department": "Finance",
                    "salary": 70000.00
                }
                """;

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post()
        .then()
            .statusCode(201)
            .contentType(ContentType.JSON)
            .body("id", notNullValue())
            .body("name", equalTo("Alice Johnson"))
            .body("email", equalTo("alice@example.com"))
            .body("department", equalTo("Finance"))
            .body("salary", notNullValue());
    }

    @Test
    @DisplayName("Should return 400 when creating employee with invalid email")
    void testCreateEmployee_InvalidEmail() {
        String requestBody = """
                {
                    "name": "Bob Smith",
                    "email": "invalid-email",
                    "department": "Engineering",
                    "salary": 75000.00
                }
                """;

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post()
        .then()
            .statusCode(400)
            .contentType(ContentType.JSON)
            .body("status", equalTo(400))
            .body("message", notNullValue());
    }

    @Test
    @DisplayName("Should return 400 when creating employee with blank name")
    void testCreateEmployee_BlankName() {
        String requestBody = """
                {
                    "name": "",
                    "email": "test@example.com",
                    "department": "Engineering",
                    "salary": 75000.00
                }
                """;

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post()
        .then()
            .statusCode(400)
            .contentType(ContentType.JSON);
    }

    @Test
    @DisplayName("Should return 400 when creating employee with negative salary")
    void testCreateEmployee_NegativeSalary() {
        String requestBody = """
                {
                    "name": "Charlie Brown",
                    "email": "charlie@example.com",
                    "department": "Engineering",
                    "salary": -50000.00
                }
                """;

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post()
        .then()
            .statusCode(400)
            .contentType(ContentType.JSON);
    }

    // ==================== GET /api/employees/{id} ====================

    @Test
    @DisplayName("Should get employee by ID and return 200")
    void testGetEmployeeById_Success() {
        // Create an employee first
        String createRequest = """
                {
                    "name": "Diana Prince",
                    "email": "diana@example.com",
                    "department": "Operations",
                    "salary": 68000.00
                }
                """;

        Long employeeId = given()
            .contentType(ContentType.JSON)
            .body(createRequest)
        .when()
            .post()
        .then()
            .statusCode(201)
            .extract()
            .path("id");

        // Now retrieve it
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/" + employeeId)
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("id", equalTo(employeeId.intValue()))
            .body("name", equalTo("Diana Prince"))
            .body("email", equalTo("diana@example.com"));
    }

    @Test
    @DisplayName("Should return 404 when employee not found")
    void testGetEmployeeById_NotFound() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/999999")
        .then()
            .statusCode(404)
            .contentType(ContentType.JSON)
            .body("status", equalTo(404))
            .body("message", containsString("not found"));
    }

    // ==================== PUT /api/employees/{id} ====================

    @Test
    @DisplayName("Should update employee and return 200")
    void testUpdateEmployee_Success() {
        // Create an employee first
        String createRequest = """
                {
                    "name": "Eve Wilson",
                    "email": "eve@example.com",
                    "department": "Sales",
                    "salary": 60000.00
                }
                """;

        Long employeeId = given()
            .contentType(ContentType.JSON)
            .body(createRequest)
        .when()
            .post()
        .then()
            .statusCode(201)
            .extract()
            .path("id");

        // Update the employee
        String updateRequest = """
                {
                    "name": "Eve Wilson Updated",
                    "email": "eve.updated@example.com",
                    "department": "Management",
                    "salary": 75000.00
                }
                """;

        given()
            .contentType(ContentType.JSON)
            .body(updateRequest)
        .when()
            .put("/" + employeeId)
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("id", equalTo(employeeId.intValue()))
            .body("name", equalTo("Eve Wilson Updated"))
            .body("salary", notNullValue());
    }

    @Test
    @DisplayName("Should return 404 when updating non-existent employee")
    void testUpdateEmployee_NotFound() {
        String updateRequest = """
                {
                    "name": "Frank Miller",
                    "email": "frank@example.com",
                    "department": "Engineering",
                    "salary": 80000.00
                }
                """;

        given()
            .contentType(ContentType.JSON)
            .body(updateRequest)
        .when()
            .put("/999999")
        .then()
            .statusCode(404)
            .contentType(ContentType.JSON);
    }

    // ==================== DELETE /api/employees/{id} ====================

    @Test
    @DisplayName("Should delete employee and return 204")
    void testDeleteEmployee_Success() {
        // Create an employee first
        String createRequest = """
                {
                    "name": "Grace Lee",
                    "email": "grace@example.com",
                    "department": "Marketing",
                    "salary": 65000.00
                }
                """;

        Long employeeId = given()
            .contentType(ContentType.JSON)
            .body(createRequest)
        .when()
            .post()
        .then()
            .statusCode(201)
            .extract()
            .path("id");

        // Delete the employee
        given()
            .contentType(ContentType.JSON)
        .when()
            .delete("/" + employeeId)
        .then()
            .statusCode(204);

        // Verify it's deleted
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/" + employeeId)
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("Should return 404 when deleting non-existent employee")
    void testDeleteEmployee_NotFound() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .delete("/999999")
        .then()
            .statusCode(404)
            .contentType(ContentType.JSON);
    }
}
