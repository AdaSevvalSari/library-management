# Library Management

Advanced OOP final project. A small library lending system written in Java.

There is no main method and no user interface. The code runs only through the JUnit tests.

## Domain

- **Items:** book, DVD, magazine. The loan period depends on the item type.
- **Patrons:** student, faculty. The borrowing limit and the daily fine depend on the patron type.
- **Operations:** add an item, register a patron, borrow, return, calculate an overdue fine, pay a fine.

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
