# Day 03 - Customer REST API

This Spring Boot application lets you create, list, find, update and delete customers. It starts empty and clears all records when it stops.

I used Java 21, Maven, Spring Boot 4.2.0, Spring Web MVC, Spring Boot Test and Springdoc OpenAPI 3.3.0 with Swagger UI.

## Build and run

In IntelliJ IDEA, open [customer-api/pom.xml](customer-api/pom.xml) as a Maven project, select JDK 21 and run `CustomerApplication`. To run the tests, right-click `CustomerApplicationTests` and choose **Run**.

From the repository root, you can also use a terminal with Java 21 and Maven on your PATH.

```sh
cd Day03/customer-api
mvn clean verify
java -jar target/customer-api-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

Run one instance at a time on port 8080. Stop the terminal process with Ctrl+C.

## Try the API

Open [Swagger UI](http://localhost:8080/swagger-ui/index.html). Select **POST /api/customers**, click **Try it out**, paste the JSON below and click **Execute**.

```json
{
  "name": "Anita",
  "email": "anita@example.com"
}
```

Use the generated `id` from the response in the other requests. For PUT, send both fields with the new values.

| Method | Path | Result |
| --- | --- | --- |
| GET | `/api/customers` | 200 with a list of customers |
| GET | `/api/customers/{id}` | 200 with one customer |
| POST | `/api/customers` | 201 with the new customer |
| PUT | `/api/customers/{id}` | 200 with the updated customer |
| DELETE | `/api/customers/{id}` | 204 with an empty body |

Malformed JSON, blank names, invalid email formats and nonnumeric IDs return 400. Looking up, updating or deleting a missing customer returns 404.

You can also open the [customer list](http://localhost:8080/api/customers) and [OpenAPI JSON](http://localhost:8080/v3/api-docs) in your browser.

## How a request works

[CustomerApplication](customer-api/src/main/java/com/training/customer/CustomerApplication.java) starts Spring Boot. Spring creates the controller, service and repository and passes their dependencies through constructors.

| Package under `com.training.customer` | Responsibility |
| --- | --- |
| `controller` | CustomerController receives HTTP requests and returns responses with the right status. |
| `service` | CustomerService checks the name and email and converts between the model and DTOs. |
| `repository` | CustomerRepository stores records in a HashMap. Synchronized methods protect the map and ID counter. |
| `model` | Customer holds the internal ID, name and email. |
| `dto` | CustomerRequest accepts name and email. CustomerResponse also includes the generated ID. |

For example, a POST goes from the controller to the service for validation. The repository assigns an ID and stores the customer. The service builds a CustomerResponse and the controller returns it with HTTP 201.

## Local test results

- `mvn clean verify` succeeded with Java 21 and Maven 3.10.2. All 6 tests passed with 0 failures, errors or skips.
- Live HTTP checks against the packaged JAR passed for all five endpoints, including 400 and 404 responses. An invalid update left the saved customer unchanged.
- Swagger UI and the OpenAPI document returned 200. The document listed all five operations.
- A concurrent test created 20 customers with distinct IDs and deleted all 20. The final list was empty.

## Blockers and next steps

No open blockers. Windows marked some generated folders as read-only during the first build. Clearing that attribute under `customer-api/target` allowed Maven to clean and rebuild.

For manual review, create a customer, update the email, check it with GET, then delete it. Repeat GET for the same ID to confirm the 404 response.
