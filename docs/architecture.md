# Employee Management Application - Architecture

## 1. Architecture Overview

The Employee Management Application follows a **three-tier architecture** with a clear separation of concerns:

```
┌─────────────────────────────────────────────┐
│         React Frontend (Port 3000)          │
│     - UI Components                         │
│     - Form Validation                       │
│     - State Management                      │
└──────────────────┬──────────────────────────┘
                   │ HTTP/JSON
                   ▼
┌─────────────────────────────────────────────┐
│   Spring Boot REST Backend (Port 8080)      │
│  ┌───────────────────────────────────────┐  │
│  │ Controllers (REST Endpoints)          │  │
│  │ - EmployeeController                  │  │
│  └─────────────────┬─────────────────────┘  │
│                    ▼                        │
│  ┌───────────────────────────────────────┐  │
│  │ Services (Business Logic)             │  │
│  │ - EmployeeService                     │  │
│  └─────────────────┬─────────────────────┘  │
│                    ▼                        │
│  ┌───────────────────────────────────────┐  │
│  │ Repositories (Data Access)            │  │
│  │ - EmployeeRepository (JPA)            │  │
│  └─────────────────┬─────────────────────┘  │
└──────────────────┬──────────────────────────┘
                   │ JDBC
                   ▼
┌─────────────────────────────────────────────┐
│      H2 Database (File-based)               │
│      - employeedb.mv.db                     │
│      - Employee table with indices          │
└─────────────────────────────────────────────┘
```

---

## 2. Component Architecture

### 2.1 Frontend (React)

**Responsibility:** User interface, form handling, state management, API communication.

#### Components

```
App.jsx (Root Component)
├── EmployeeList.jsx
│   ├── EmployeeTable.jsx
│   ├── AddButton
│   ├── ActionButtons (View, Edit, Delete)
│   └── Confirmation Dialog
├── EmployeeForm.jsx
│   ├── TextInput (name, email, department)
│   ├── NumberInput (salary)
│   ├── ValidationErrors
│   ├── SubmitButton
│   └── CancelButton
├── EmployeeDetail.jsx (optional)
│   └── Read-only employee information
└── Navigation.jsx
    ├── Home
    ├── Add Employee
    └── Settings (optional)
```

#### Services

- **EmployeeService.js** — HTTP client for API communication
  - `getAllEmployees()` → GET /api/employees
  - `getEmployeeById(id)` → GET /api/employees/{id}
  - `createEmployee(data)` → POST /api/employees
  - `updateEmployee(id, data)` → PUT /api/employees/{id}
  - `deleteEmployee(id)` → DELETE /api/employees/{id}

#### State Management

- Use React hooks (useState, useEffect, useContext) for state management
- Alternative: Redux or Zustand for complex state

### 2.2 Backend (Spring Boot)

**Responsibility:** REST API endpoints, business logic, data validation, database transactions.

#### Layer 1: Controller Layer

**Class:** `EmployeeController.java`

```
@RestController
@RequestMapping("/api/employees")
├── @GetMapping → List all employees
├── @GetMapping("/{id}") → Get employee by ID
├── @PostMapping → Create new employee
├── @PutMapping("/{id}") → Update employee
└── @DeleteMapping("/{id}") → Delete employee
```

**Responsibilities:**
- Accept HTTP requests
- Validate request format (JSON parsing)
- Call service layer
- Return HTTP responses with appropriate status codes
- Handle exceptions (return 400, 404, 500)

#### Layer 2: Service Layer

**Class:** `EmployeeService.java`

```
├── getAllEmployees() → returns List<Employee>
├── getEmployeeById(id) → returns Employee or throws NotFoundException
├── createEmployee(employee) → validates & saves, returns saved Employee
├── updateEmployee(id, employee) → validates, updates, returns updated Employee
└── deleteEmployee(id) → validates existence, deletes, handles not found
```

**Responsibilities:**
- Business logic implementation
- Data validation (name, email, department, salary)
- Handle business rule exceptions
- Transaction management
- Logging

#### Layer 3: Repository Layer

**Interface:** `EmployeeRepository extends JpaRepository<Employee, Long>`

```
extends JpaRepository<Employee, Long>
├── findById(id) → Optional<Employee>
├── findAll() → List<Employee>
├── save(employee) → Employee
├── deleteById(id) → void
└── Custom queries (optional)
```

**Responsibilities:**
- Database CRUD operations via Spring Data JPA
- Custom SQL queries if needed
- Query optimization with indices

#### Layer 4: Entity Layer

**Class:** `Employee.java` (JPA Entity)

```
@Entity
@Table(name = "employees")
├── @Id @GeneratedValue id (Long)
├── name (String)
├── email (String)
├── department (String)
└── salary (BigDecimal)
```

**Responsibilities:**
- Database table mapping
- Field validation annotations (optional: @NotBlank, @Email, @DecimalMin)

### 2.3 Database Layer

**Database:** H2 (File-based)

#### Table: `employees`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier |
| name | VARCHAR(255) | NOT NULL | Employee name |
| email | VARCHAR(255) | NOT NULL | Email address |
| department | VARCHAR(100) | NOT NULL | Department |
| salary | DECIMAL(10,2) | NOT NULL | Annual salary |

#### Indices

```
PRIMARY KEY (id)
INDEX idx_name (name)           -- for sorting/searching
INDEX idx_email (email)         -- for unique constraint (optional)
INDEX idx_department (department) -- for filtering
```

#### H2 Configuration

- **File Location:** `./employeedb.mv.db`
- **JDBC URL:** `jdbc:h2:./employeedb`
- **Driver:** `org.h2.Driver`
- **Username:** `sa`
- **Password:** (empty)
- **H2 Console:** Available at `http://localhost:8080/h2-console` (development only)

---

## 3. Communication Flow

### 3.1 API Flow

#### Example: Add Employee

```
1. User fills form (name, email, department, salary)
2. Frontend validates locally
3. Frontend → POST /api/employees (with JSON body)
4. Backend Controller receives request
5. Controller → Service.createEmployee()
6. Service validates input
7. Service → Repository.save()
8. Repository → H2 Database INSERT
9. Database returns saved employee (with generated id)
10. Service → Controller returns employee
11. Controller → Frontend (201 Created + JSON response)
12. Frontend updates employee list
13. User sees success message
```

#### Example: List Employees

```
1. Frontend loads → useEffect calls EmployeeService.getAllEmployees()
2. Frontend → GET /api/employees
3. Backend Controller receives request
4. Controller → Service.getAllEmployees()
5. Service → Repository.findAll()
6. Repository → H2 Database SELECT
7. Database returns List<Employee>
8. Service → Controller returns list
9. Controller → Frontend (200 OK + JSON array)
10. Frontend renders table with employees
```

### 3.2 Data Flow

```
User Input (Form) 
    ↓
Frontend Validation 
    ↓
EmployeeService.js (HTTP POST/PUT/DELETE)
    ↓
EmployeeController.java (REST Endpoint)
    ↓
EmployeeService.java (Business Logic)
    ↓
EmployeeRepository.java (JPA Query)
    ↓
H2 Database (JDBC)
    ↓
Database Response
    ↓
Back to Controller → Frontend
    ↓
UI Update
```

---

## 4. Technology Choices

### Backend

| Technology | Version | Reason |
|------------|---------|--------|
| Java | 11+ | Stable, widely used, strong typing |
| Spring Boot | 2.7+ / 3.x | Rapid development, opinionated framework |
| Spring Data JPA | Latest | Simplified database access, reduces boilerplate |
| H2 Database | Latest | Lightweight, file-based, zero-configuration |
| Maven | 3.8+ | Build and dependency management |

### Frontend

| Technology | Reason |
|-----------|--------|
| React | Component-based, large ecosystem, easy to learn |
| Fetch API / Axios | Simple HTTP client for API calls |
| CSS3 / Tailwind (optional) | Styling, responsive design |

### Testing

| Framework | Responsibility |
|-----------|-----------------|
| JUnit 5 | Unit testing (Service, Repository) |
| Mockito | Mocking dependencies |
| REST Assured | API endpoint testing |
| Playwright | End-to-end UI testing |

---

## 5. Deployment Architecture

### Development Environment

```
Local Machine
├── Frontend: npm start (http://localhost:3000)
├── Backend: mvn spring-boot:run (http://localhost:8080)
└── Database: ./employeedb.mv.db (local file)
```

### Production Environment (Future)

```
Web Server (Nginx/Apache)
    ↓
    ├── Frontend (React Build artifacts)
    └── Backend (Spring Boot JAR)
        ↓
        Database (H2 or PostgreSQL/MySQL)
```

---

## 6. Security Considerations

- **Input Validation:** Validate all fields in Service layer
- **SQL Injection:** Prevented by using JPA parameterized queries
- **CORS:** Enable CORS for localhost:3000 (development), restrict in production
- **HTTP:** Use HTTPS in production
- **Error Handling:** Don't expose internal error details to frontend
- **No Authentication:** Not required per requirements (future enhancement)

---

## 7. Testing Architecture

### Unit Testing (JUnit 5 + Mockito)

```
EmployeeServiceTest
├── Test createEmployee validation
├── Test getEmployeeById not found case
├── Test updateEmployee
└── Test deleteEmployee

EmployeeControllerTest (optional)
├── Mock EmployeeService
├── Test controller methods
└── Verify HTTP status codes
```

### API Testing (REST Assured)

```
EmployeeApiTest
├── Test GET /api/employees
├── Test POST /api/employees
├── Test PUT /api/employees/{id}
├── Test DELETE /api/employees/{id}
├── Test error cases (404, 400, 500)
└── Test request/response validation
```

### UI Testing (Playwright)

```
EmployeeListTest
├── Test load employee list
├── Test sort by column
├── Test pagination (if implemented)
└── Test navigation

EmployeeFormTest
├── Test add employee form
├── Test form validation
├── Test edit employee form
└── Test delete with confirmation

EmployeeWorkflowTest
├── Test Add → List → Edit → Delete workflow
└── Test error handling in UI
```

---

## 8. Error Handling Strategy

### Backend Error Handling

```
@RestController
├── @ExceptionHandler(NotFoundException)
│   └── Return 404 with message
├── @ExceptionHandler(BadRequestException)
│   └── Return 400 with validation errors
└── @ExceptionHandler(Exception)
    └── Return 500 with generic message
```

### Frontend Error Handling

```
EmployeeService.js
├── Try/Catch for API calls
├── Return error response
└── Frontend displays user-friendly message

UI Components
├── Show error toast/alert
├── Provide retry options
└── Log errors to console
```

---

## 9. Scalability Considerations

### Current Design

- **Single Instance:** No load balancing required
- **Database:** H2 is file-based (suitable for single instance)
- **API:** RESTful design allows horizontal scaling (future)

### Future Enhancements

- Add pagination to employee list (query parameter: page, size)
- Add caching layer (Redis) for frequently accessed data
- Migrate to PostgreSQL/MySQL for multi-instance support
- Implement database connection pooling
- Add API rate limiting

---

## 10. Summary

- **3-Tier Architecture:** Clean separation of Controller → Service → Repository → Database
- **Technology Stack:** Java/Spring Boot (backend), React (frontend), H2 (database)
- **Communication:** RESTful HTTP/JSON API
- **Testing:** Unit (JUnit), API (REST Assured), UI (Playwright)
- **Database:** File-based H2 with proper indices
- **Error Handling:** Comprehensive exception handling at all layers
- **Maintainability:** Code follows SOLID principles and Clean Code practices
