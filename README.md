# Library Management

Advanced OOP final project. A small library lending system written in Java.

There is no main method and no user interface. The code runs only through the JUnit tests.

## Domain

- **Items:** book, DVD, magazine. The loan period depends on the item type.
- **Patrons:** student, faculty. The borrowing limit and the daily fine depend on the patron type.
- **Operations:** add an item, register a patron, borrow, return, calculate an overdue fine, pay a fine.

## Rules

| Item | Loan period |
|---|---|
| Book | 21 days |
| DVD | 7 days |
| Magazine | 14 days |

| Patron | Borrowing limit | Daily fine |
|---|---|---|
| Student | 3 items | 1.00 |
| Faculty | 10 items | 0.50 |

A patron with an unpaid fine cannot borrow new items.

## Design

- `Library` is the single entry point (Facade).
- `PatronPolicy` and `FineCalculator` hold the rules that can change (Strategy).
- `LibraryItemFactory` and `PatronFactory` create the right objects from a type (Factory).
- `LoanListener` gets a message when an item is borrowed or returned. `LoanStatistics` uses it to count loans and fines (Observer).
- `CappedFineCalculator` wraps another `FineCalculator` and puts a maximum on the fine (Decorator).
- All errors extend `LibraryException`, an unchecked exception.
- Methods that need a date take it as a parameter. The system clock is never read.

### Class diagram

![UML class diagram](docs/uml.png)

The PlantUML source of the diagram is in [docs/uml.puml](docs/uml.puml).

## Project structure

```
src/main/java/com/library
├── event       LoanListener, LoanStatistics
├── exception   custom exceptions
├── factory     LibraryItemFactory, PatronFactory
├── model       LibraryItem, Book, Dvd, Magazine, Patron, Loan
├── policy      PatronPolicy, FineCalculator and their implementations
├── service     Library
└── util        InputValidator
```

## Requirements

- JDK 21
- No Maven installation is needed. The project uses the Maven Wrapper.

## Running the tests

Windows:

```
mvnw.cmd test
```

Linux / macOS:

```
./mvnw test
```

You can also run the tests from the Test Explorer in VS Code (Extension Pack for Java).

## Test coverage

There are 146 tests and all of them pass. JaCoCo measures the coverage when the tests run:

| Lines | Branches | Methods |
|---|---|---|
| 100% | 100% | 100% |

After `mvnw.cmd test`, the full coverage report is in `target/site/jacoco/index.html`.
