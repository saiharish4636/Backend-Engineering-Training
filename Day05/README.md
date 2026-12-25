# Day 05 - Employee Management System

## About the Project

This is my Day 05 Backend Engineering project. I continued working on my Day 04 Employee Management System and added testing.

This project is built using Java and Spring Boot. It allows users to manage employee details through REST APIs.

## Features

- Add a new employee
- View all employees
- View employee details by ID
- Update employee details
- Delete an employee
- Search employees by name or department
- View employees using pagination
- Validate employee details
- Handle errors with proper responses

## Testing

I added tests to check whether the application is working correctly.

- **JUnit 5:** Used to write test cases.
- **Mockito:** Used to mock the repository while testing the service.
- **Service Testing:** Checks the business logic.
- **Controller Testing:** Checks API responses using MockMvc.

## Technologies Used

- Java
- Spring Boot
- Spring Data JPA
- MySQL
- Maven
- JUnit 5
- Mockito
- Git and GitHub

## How to Run the Project

1. Open the `employee-management` folder.
2. Open the terminal in that folder.
3. Run the following command to test the project:

```powershell
.\mvnw.cmd test
```

4. To build the project, run:

```powershell
.\mvnw.cmd clean verify
```

5. To start the application, run:

```powershell
.\mvnw.cmd spring-boot:run
```

## What I Learned

- How to write test cases using JUnit.
- How to use Mockito for mocking.
- How to test service and controller layers.
- How to test REST APIs.
- How to check and fix errors during testing.

## Conclusion

Through this project, I got practical experience with testing a Spring Boot application. I also improved my understanding of unit testing, API testing and debugging.