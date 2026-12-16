# Day 02 - Customer Transaction Management System

Lakshman Kumar Reddy | Backend Engineering | 15-12-2026

This Java 21 console app starts empty. Enter your own customers and transactions in the Run console. The app calculates totals from the entries in the current session. All records are cleared when you exit.

## Run the app

Open [pom.xml](customer-transaction-app/pom.xml) in IntelliJ IDEA, choose JDK 21 and run [Main.java](customer-transaction-app/src/main/java/com/training/Main.java).

From the Maven project folder, you can also run these commands.

```powershell
mvn clean verify
java -jar target/customer-transaction-app-1.0.0-SNAPSHOT.jar
```

## Using the menu

1. Register a customer with a unique positive ID and a name.
2. List the customers registered so far.
3. Enter a registered customer ID, a unique positive transaction ID, the date (`YYYY-MM-DD`), `CREDIT` or `DEBIT`, and the amount. Use today or an earlier date and a positive amount with at most two decimal places.
4. Enter a customer ID to see that customer's transactions and totals.
5. View totals for all customers.

Choose `0` to exit. For interactive input, run `Main.java`. The values in the JUnit tests are only used during testing.

## How it works

`Main` reads the input. `Ledger` keeps customers in a `HashMap` and transactions in an `ArrayList`. A stream filters the list by customer ID.

`Credit` and `Debit` extend `Transaction`. Both store a positive amount. When the `Summary` record is built, `signedAmount()` returns a positive value for a credit and a negative value for a debit.

## Tests

All 46 JUnit tests passed in the local `mvn clean verify` build. Run `mvn test` to check IDs, amounts, dates, input errors and summary calculations.
