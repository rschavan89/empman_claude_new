# Employee Management Application

A full-stack Employee Management application built with **React** (frontend), **Spring Boot** (backend), and **H2** (database).

## Features

- ✅ Add new employees
- ✅ List all employees
- ✅ View employee details
- ✅ Edit employee information
- ✅ Delete employees
- ✅ Input validation (frontend & backend)
- ✅ Persistent data storage with H2 database
- ✅ RESTful API design
- ✅ Clean, responsive UI

## Technology Stack

### Backend
- **Java 11+**
- **Spring Boot 2.7+** or **3.x**
- **Spring Data JPA**
- **H2 Database** (file-based)
- **Maven** (build tool)

### Frontend
- **React 18+**
- **Axios** (HTTP client)
- **CSS3** (styling)

### Testing
- **JUnit 5** (backend unit tests)
- **Mockito** (mocking framework)
- **REST Assured** (API testing)
- **React Testing Library** (component tests)
- **Playwright** (e2e testing)

## Project Structure

```
empman_claude_new/
├── docs/
│   ├── requirements.md        # Functional & non-functional requirements
│   ├── architecture.md        # System architecture & design
│   ├── design-review.md       # Architectural review findings
│   └── impl-plan.md          # Implementation plan & task breakdown
├── backend/                   # Spring Boot REST API
│   ├── pom.xml               # Maven dependencies
│   └── src/
│       ├── main/
│       │   ├── java/com/empman/
│       │   │   ├── model/        # Employee entity
│       │   │   ├── service/      # Business logic
│       │   │   ├── controller/   # REST endpoints
│       │   │   ├── repository/   # Data access
│       │   │   ├── exception/    # Custom exceptions
│       │   │   └── config/       # Configuration
│       │   └── resources/
│       │       └── application.properties
│       └── test/
│           └── java/com/empman/
├── frontend/                  # React application
│   ├── package.json
│   ├── public/
│   └── src/
│       ├── components/        # React components
│       ├── services/          # API client
│       ├── pages/             # Page components
│       ├── App.jsx
│       └── index.js
├── README.md
├── CLAUDE.md                  # Claude Code guidance
└── .gitignore
```

## Prerequisites

- **Java 11+** — [Download Java](https://www.oracle.com/java/technologies/downloads/)
- **Maven 3.8+** — [Download Maven](https://maven.apache.org/download.cgi)
- **Node.js 14+** — [Download Node.js](https://nodejs.org/)
- **Git** — [Download Git](https://git-scm.com/)

## Getting Started

### 1. Backend Setup

```bash
cd backend

# Build the project
mvn clean install

# Run the application (starts on http://localhost:8080)
mvn spring-boot:run
```

The backend will be available at `http://localhost:8080`

**H2 Console:** `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:./employeedb`
- Username: `sa`
- Password: (leave empty)

### 2. Frontend Setup

```bash
cd frontend

# Install dependencies
npm install

# Start development server (starts on http://localhost:3000)
npm start
```

The frontend will be available at `http://localhost:3000`

## API Endpoints

### Employees API

```
GET    /api/employees          # List all employees
GET    /api/employees/{id}     # Get employee by ID
POST   /api/employees          # Create new employee
PUT    /api/employees/{id}     # Update employee
DELETE /api/employees/{id}     # Delete employee
```

### Request Body (POST/PUT)

```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "department": "Engineering",
  "salary": 75000.00
}
```

### Response (Success)

```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "department": "Engineering",
  "salary": 75000.00
}
```

## Testing

### Backend Tests

```bash
cd backend

# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=EmployeeServiceTest

# Run with coverage report
mvn test jacoco:report
```

### Frontend Tests

```bash
cd frontend

# Run component tests
npm test

# Run e2e tests
npx playwright test

# View Playwright test report
npx playwright show-report
```

## Development Commands

### Backend

```bash
cd backend

# Build
mvn clean install

# Run
mvn spring-boot:run

# Run tests
mvn test

# Build production JAR
mvn package
```

### Frontend

```bash
cd frontend

# Install dependencies
npm install

# Start dev server
npm start

# Build for production
npm run build

# Run tests
npm test

# Run e2e tests
npx playwright test
```

## Database

The application uses **H2 Database** with file-based persistence.

- **Database File:** `./employeedb.mv.db` (created automatically)
- **JDBC URL:** `jdbc:h2:./employeedb`
- **Credentials:** 
  - Username: `sa`
  - Password: (empty)

### Schema

**Table: employees**

| Column | Type | Constraint |
|--------|------|-----------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| name | VARCHAR(255) | NOT NULL |
| email | VARCHAR(255) | NOT NULL |
| department | VARCHAR(100) | NOT NULL |
| salary | DECIMAL(10,2) | NOT NULL |

## File Structure Details

### Backend Key Files

- `src/main/java/com/empman/model/Employee.java` — JPA entity
- `src/main/java/com/empman/service/EmployeeService.java` — Business logic
- `src/main/java/com/empman/controller/EmployeeController.java` — REST endpoints
- `src/main/java/com/empman/repository/EmployeeRepository.java` — Data access
- `src/main/resources/application.properties` — Configuration

### Frontend Key Files

- `src/App.jsx` — Main app component
- `src/components/EmployeeList.jsx` — Employee listing
- `src/components/EmployeeForm.jsx` — Add/edit form
- `src/services/EmployeeService.js` — API client

## Troubleshooting

### Backend Issues

**Port 8080 already in use:**
```properties
# In application.properties
server.port=8081
```

**H2 database locked:**
- Restart the application
- Delete `employeedb.mv.db` file

**CORS errors from frontend:**
- Ensure CORS is configured in `CorsConfig.java`
- Check `spring.web.cors.allowed-origins` in properties

### Frontend Issues

**Cannot connect to backend:**
- Verify backend is running on port 8080
- Check `REACT_APP_API_BASE_URL` in `.env`
- Check browser console for CORS errors

**Port 3000 already in use:**
```bash
npm start -- --port 3001
```

## Documentation

For detailed information, see:
- `docs/requirements.md` — Complete requirements
- `docs/architecture.md` — System architecture
- `docs/design-review.md` — Design review findings
- `docs/impl-plan.md` — Implementation plan
- `CLAUDE.md` — Claude Code development guidance

## Contributing

1. Create a feature branch
2. Make changes
3. Write/update tests
4. Commit with clear messages
5. Create pull request

## License

This project is provided as-is for educational purposes.

## Support

For issues or questions, refer to:
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [React Documentation](https://react.dev)
- [H2 Database Documentation](https://www.h2database.com)

---

**Happy Coding! 🚀**
