Day 02 - Customer Transaction Management System

Mungara Sai Harish | Backend Engineering | 15-12-2026

For Day 2, I worked on a Java 21 console app to register customers and record credits and debits. You can search transactions and check the totals for each customer. The app keeps everything in memory, so the records clear when you exit.


How to run
Open pom.xml in IntelliJ IDEA, select JDK 21 and run Main.java.

Or run these commands from the repository root with Maven installed.

cd Day02\customer-transaction-app
mvn clean verify
java -jar target/customer-transaction-app-1.0.0-SNAPSHOT.jar

Tests
All 68 JUnit tests passed locally. View the successful GitHub Actions run.

