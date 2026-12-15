# Day 02 practice guide

Use this guide with the [README](README.md) and the [Java sources](customer-transaction-app/src/main/java/com/training). The times are a suggested schedule. Record your own time and quiz results separately.

## Phase 1 · Concepts and code tour (90 minutes)

### Trace one request

Choose option 4. The console parses a positive amount as a `BigDecimal` and reads the type and date. The service validates the completed record, verifies its owner and calls `save`. The repository rejects duplicate IDs before appending. Option 11 fetches only that customer's entries and computes their totals. Follow those calls in order, then try a transaction for a missing ID and find the last method reached.

### Read the project file by file

All production paths below are relative to `src/main/java/com/training`. Read the models first, then the two storage implementations, the services and finally the console.

| File | Responsibility and connections | Concept to practise |
|---|---|---|
| `model/Customer.java` | Holds an ID, name, email and phone. Getters expose values to validation and tables. Updating replaces the object while existing snapshots stay valid. | Encapsulation, private final fields, constructor, overriding `toString` |
| `model/Transaction.java` | Carries a posting from the console to validation, storage and reports. Components include the customer ID, so updating a customer's contact details leaves the history intact. | Record accessors, generated equality and immutable component types |
| `model/TransactionType.java` | Defines the two possible directions. Input parsing and report filters use the same constants. | Enum and identity comparison |
| `repository/Repository.java` | Describes how to save, search, list and check existence for a chosen entity and key. | Interface, generic types, abstraction |
| `repository/CustomerRepository.java` | Maps IDs to customers. `putIfAbsent` protects the first entry and `replace` only updates a known key. Adds an update operation used by CustomerService. | HashMap, Optional, defensive snapshots |
| `repository/TransactionRepository.java` | Keeps insertion order, searches by ID and blocks a duplicate before append. TransactionService calls it through the generic interface. | ArrayList, polymorphism, `findFirst`, `List.copyOf` |
| `util/InputValidator.java` | Checks customer fields and transaction values before either service writes. It has no dependency on Scanner, so programmatic calls obey the same rules. | Static helpers, regex, null checks, `scale`, `signum` and `LocalDate` |
| `service/CustomerService.java` | Validates adds and replacements, sorts by ID, searches by name and offers both optional and required lookup. TransactionService uses required lookup. | Constructor injection, lambda, comparator, `orElseThrow` |
| `service/TransactionService.java` | Checks the customer, saves transactions, and filters or sorts immutable snapshots for the console and reports. | Generic dependency, method references, stream pipelines |
| `service/ReportService.java` | Derives totals and maximum from a list. The nested `Summary` record computes net, volume and average for either scope. | `map`, `reduce`, `max`, `count`, rounding and composition |
| `exception/CustomerNotFoundException.java` | Explains a missing ID when an operation needs an existing customer. Raised by required lookup or update and handled at the menu. | Inheritance from RuntimeException, passing context to `super` |
| `exception/DuplicateCustomerException.java` | Reports a repeated ID when registering, including direct repository attempts. | Typed unchecked exception |
| `exception/DuplicateTransactionException.java` | Reports an ID already used by any customer. The console can stop before collecting more fields. | Typed exception and early exit |
| `exception/InvalidTransactionException.java` | Carries a specific failed validation rule from the validator through the service to the menu. | Exception propagation |
| `console/ConsoleInput.java` | Reads complete lines, trims surrounding space, parses numbers, ISO dates and case-insensitive enum names. Wraps parsing mistakes with useful messages. | Scanner, string parsing and exception chaining |
| `console/ConsoleApp.java` | Dispatches choices, handles errors and end-of-input, and prints summaries and tables to a supplied stream. | Arrow-style switch statements, loops, catch blocks and dependency injection |
| `Main.java` | Creates one graph of shared repositories and services and starts the console. Closing the scanner ends the input session. | Composition, try-with-resources |

Tests live in `src/test/java/com/training`. Run an individual suite with `mvn "-Dtest=ReportServiceTest" test` from the Maven project.

| File | What to observe |
|---|---|
| `CustomerServiceTest.java` | Fresh repositories in `@BeforeEach` isolate cases. Parameterized bad inputs exercise the validator through the service. Tests verify failed updates preserve the original. |
| `TransactionServiceTest.java` | A pair of customers and three records make filtering, sorting and equality boundaries visible. `assertThrows` and list comparisons check failed writes. |
| `ReportServiceTest.java` | Builds actual service objects and checks the supplied example, a negative net, decimal arithmetic, rounding, empty histories and customer isolation. |
| `ConsoleAppTest.java` | A Scanner over a string and an in-memory PrintStream exercise the same menu as Main without needing keyboard input. |

### Design observations

- A `Repository<Transaction, Integer>` reference can refer to any implementation with those type parameters. Java checks the entity and key types at compile time. At runtime, method dispatch selects the implementation passed to the constructor.
- Customer lookup by ID usually takes constant time. A transaction search examines up to the entire list. This trade-off keeps the exercise simple. Taking a snapshot also costs time and memory proportional to the number of entries.
- A stream describes a sequence of transformations. In `total`, `filter` keeps one direction, `map` extracts amounts and `reduce` adds them from zero. A sorted view ends in `toList` without reordering the original transactions.
- A search can miss. `ofNullable` wraps a map lookup and `Optional.empty()` represents no result. `isPresent` checks existence, `ifPresent` detects an early duplicate, `ifPresentOrElse` prints a transaction or a message, `orElse` supplies zero for an empty maximum and `orElseThrow` enforces a required customer.
- Compare amounts numerically with `compareTo`. For example, `10.00` and `10` have equal numeric values and different scales. Reject excess precision before saving. Round only a calculated average.
- Maven compiles production code and tests separately. JUnit is test-scoped, so the executable JAR needs only Java. See the [lifecycle table](README.md#maven-lifecycles) and practise the debugger steps below.

## Phase 2 · Independent replication (60 minutes)

In a separate practice folder, save this as `Starter.java`. Use a JDK 21 shell and run `java Starter.java`.

```java
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;

class Starter {
    record Entry(int customerId, BigDecimal amount) {}

    public static void main(String[] args) {
        var names = new HashMap<Integer, String>();
        names.put(1, "Ana");
        var entries = new ArrayList<Entry>();
        entries.add(new Entry(1, new BigDecimal("12.50")));
        entries.add(new Entry(1, new BigDecimal("7.25")));
        BigDecimal total = entries.stream()
                .filter(entry -> entry.customerId() == 1)
                .map(Entry::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println(names.get(1) + " " + total);
    }
}
```

The first checkpoint is `Ana 19.75`. Spend 15 minutes changing the data and predicting the output. Then spend 30 minutes reproducing the calculation in a blank Maven project. Copy only the POM, change its artifact ID to `replication`, put `Main` in `src/main/java/com/training` and add the matching package declaration. Extract Entry, move storage behind an interface and inject it into a service. Leave printing in Main. Add a JUnit test under the parallel test tree.

For the last 15 minutes, independently add a second customer with a credit of 100 and a debit of 3.50 for Ana. Keep the other customer out of Ana's total. Verify Ana's net is 16.25, the second customer's net is 100.00 and a repeated transaction ID leaves both totals unchanged. Run `mvn validate`, `mvn test` and `mvn clean verify`. Inspect the JAR and `target/surefire-reports` after the last command.

## Phase 3 · Build from scratch (4 hours)

| Time | Milestone | Check before moving on |
|---|---|---|
| 0–45 min | Create the POM, models and exception types | Compile with release 21 |
| 45–90 min | Implement both repositories | A duplicate never replaces the first value |
| 90–150 min | Add validation and services | Unregistered IDs fail and sorted results preserve storage order |
| 150–180 min | Calculate reports | Match the four-entry example, including net and volume |
| 180–240 min | Wire Main, complete the menu and test it manually | Recover from malformed input, display a summary and exit |

## Phase 4 · Testing, debugging and peer review (60 minutes)

### VS Code walkthrough

1. Open `customer-transaction-app` in VS Code with the Extension Pack for Java. Use **Java: Configure Java Runtime** in the command palette and check the project uses JDK 21. Wait for Maven import.
2. Click the gutter beside an executable line to add a red breakpoint. Open `Main.java` and choose **Debug** above `main` or press **F5** and select Java. Type menu input in the integrated terminal. For direct service calls, choose **Debug Test** above the indicated JUnit method.
3. Use **F10** to execute the current line without following the call, **F11** to enter a method, **Shift+F11** to finish it and return, and **F5** to resume. In **Variables**, expand `this` and follow the service field to the repository and its map or list. Watch `customers.size()` inside CustomerRepository and `transactions.size()` inside TransactionRepository. Expand the map entries or list indices to inspect values.
4. In **Run and Debug**, enable caught exceptions when tracing handled errors. The console normally prints only the message. For an uncaught failure, start at the exception type and message, inspect any `Caused by` section, and locate the first `com.training` frame. Click its file and line number, then inspect its caller in **Call Stack**.

| Reproduction | Breakpoint and expected observation | Root cause to check |
|---|---|---|
| Register 101 twice | Pause at `findCustomerById` in `saveCustomer`. The second lookup contains the original. Debug `duplicateCannotOverwriteOriginal` to reach `putIfAbsent` directly. | The key already exists. The early menu check and the storage check both preserve the original. |
| Enter 0 or 1.234 for an existing customer and complete the other prompts | Pause in `validateTransaction`. Inspect `amount().signum()` and `amount().scale()` on the transaction. Step through to the throw. | Zero fails positivity. The second value has three decimals. Neither reaches save. |
| Add a transaction for 999 before registration | Pause in `requireCustomer` and inspect the empty Optional. Check the customer map. | A valid integer may still lack a corresponding customer. |
| Compare an incorrect total to the four-entry example | Debug `matchesTrainingExample`. Pause in `total`, inspect the list, type and amounts, then pause in `Summary.net`. Expect 8000 credit and 2000 debit. | If either subtotal differs, check the input, filter direction and customer scope. If both match and the result is 10000, check for addition where net requires subtraction. |

The observations are reproducible checkpoints from the code and test cases. Record your own VS Code session separately.

Spend the final review minutes running `mvn clean verify`, reading each failed assertion if any, and inspecting `git diff origin/main...HEAD`. Check for leaked collections, swallowed exceptions, generated files and unrelated changes. In the PR, give the reviewer the four-entry example and ask them to check duplicate handling, precision and summary isolation. Record their response only after it arrives.

## Phase 5 · Self-quiz and evidence (30 minutes)

Answer independently without AI assistance. Record the score and evidence in the [README](README.md#training-evidence).

1. What does each type parameter in the repository interface guarantee, and which method implementation runs at runtime?
2. How would the cost of finding a transaction change if transaction storage were keyed by ID?
3. When should a failed lookup produce an empty result, and when should it raise a domain exception?
4. How would you test an amount threshold against values of different decimal scales and prove that rejected transactions leave data intact?
5. Which Maven phases run when you execute `mvn clean verify`, and where would you look for evidence of a failing test?
