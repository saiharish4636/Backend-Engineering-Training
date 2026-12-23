# Employee Management CRUD REST API

Complete Spring Boot REST API using Java 27, Spring MVC, Spring Data JPA and MySQL.

## Requirements
- JDK 27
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
