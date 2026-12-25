# Employee Management CRUD REST API

Complete Spring Boot REST API using Java 21, Spring MVC, Spring Data JPA and MySQL.

## Requirements
- JDK 21
- MySQL Server running locally
- Internet connection for the first Maven bootstrap and dependency download

## Database
Run in MySQL Workbench:

```sql
CREATE DATABASE employee_db;
```

## Configure password securely
Do not save your MySQL password in this project or commit it to GitHub.

In PowerShell, from the project root, set the password for the current terminal session:

```powershell
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
```

Replace the placeholder locally with your own MySQL password.

## Start the application on Windows

Open PowerShell in the folder containing `pom.xml` and run:

```powershell
.\mvnw.cmd spring-boot:run
```

The included `mvnw.cmd` downloads Apache Maven 3.9.11 into your user `.m2` folder the first time, then runs Maven. An internet connection is required for that first download.

## REST endpoints

| HTTP method | URL | Purpose |
|---|---|---|
| POST | `http://localhost:8080/api/employees` | Create employee |
| GET | `http://localhost:8080/api/employees` | List employees |
| GET | `http://localhost:8080/api/employees/1` | Find employee by ID |
| PUT | `http://localhost:8080/api/employees/1` | Update employee |
| DELETE | `http://localhost:8080/api/employees/1` | Delete employee |

Example POST JSON:

```json
{
  "name": "Sai Harish",
  "email": "saiiharishh@gmail.com",
  "department": "IT",
  "salary": 35000
}
```

Hibernate creates/updates the `employees` table automatically when the app starts.


## Day 4 additions

- Bean Validation checks name, email, department and salary on create/update.
- Invalid request bodies return HTTP 400 with a consistent JSON error body.
- Missing employee IDs return HTTP 404 with the same error structure.
- Search: `GET /api/employees?name=sai` and/or `?department=IT`.
- Pagination: `GET /api/employees?page=0&size=5` (page starts at 0; size must be 1-100).
- Search and pagination can be combined. Results are always ordered by employee ID ascending for stable pages.
- Import `postman/Employee-Management-Day4.postman_collection.json` into Postman for the test requests.

Example error response:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Input validation failed",
  "path": "/api/employees",
  "validationErrors": { "email": "Email must be valid" }
}
```

## Day 05 automated tests

Run the JUnit 5 and Spring MVC/MockMvc tests from this directory:

```powershell
.\mvnw.cmd test
```

The service tests use Mockito to mock `EmployeeRepository`; the controller tests exercise the MVC layer with MockMvc and mock `EmployeeService`. A running MySQL server is not required for these tests.
