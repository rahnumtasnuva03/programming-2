# Campus Library – Lending Desk

A Java console application for a small campus library. The librarian can register books, magazines and members, lend and return items, view active loans and sort the catalogue. The program stores data locally and restores it on the next run.

**Contributor:** the submitting student must add their actual name before submission. Project files and local Git history were prepared with assistance; follow the instructor's disclosure and individual-work rules.

## Requirements

- JDK 17 or newer (`java -version`, `javac -version`)
- Apache Maven 3.9+ (`mvn -version`)
- Internet access on the first Maven build to download plugins and JUnit

## Build, test and run

Run these commands from the project root:

```sh
mvn clean verify
java -jar target/campus-library-1.0.0.jar
```

To run just the JUnit suite: `mvn test`. To use another data file: `java -jar target/campus-library-1.0.0.jar data/demo.tsv`. The default file is `data/library.tsv`; it is created on the first save and ignored by Git. Existing data is loaded at startup. Do not run two instances against the same file.

If Maven is unavailable, the main program has no external runtime dependencies. On Linux/macOS/Git Bash, run `bash scripts/smoke-test.sh` for an independent compile and end-to-end test. This does not replace the Maven/JUnit suite.

## Sample usage

Start with an empty data file. Enter each value at the corresponding prompt:

| Menu | Input | Expected result |
|---|---|---|
| 1 Add book | B1, Algorithms, A. Author | Book added; saved |
| 2 Add magazine | M1, Science Weekly, November | Magazine added; saved |
| 3 Register member | S1, Sam | Member registered; saved |
| 4 List catalogue | 2 (loan period) | M1 (7 days) before B1 (14 days) |
| 5 Borrow item | B1, S1 | Due date is 14 calendar days from today |
| 5 Borrow item | B1, S1 | Domain error: item already on loan |
| 7 List active loans | None | Loan shows borrower, dates and overdue status |
| 0 Exit | None | Exit; restart to verify loan was restored |
| 6 Return item | B1 | Loan removed, item available again |

## OOP and technical requirements

| Requirement | Evidence |
|---|---|
| Encapsulation | Private fields, validated constructors, immutable domain objects, unmodifiable collection snapshots |
| Abstraction | `LibraryItem` abstract class and `CatalogueOrder` interface |
| Inheritance and polymorphism | `Book`, `Magazine`; `Loan` invokes overridden `loanDays()` through `LibraryItem` |
| Relationships | `Loan` associates an item and a member; `LibraryService` manages the collections; see UML multiplicities |
| Generics and sorting | `Map<String, LibraryItem>`, `List<LibraryItem>`, `Comparator<LibraryItem>`; title/period ordering |
| Exceptions and validation | `LibraryException`, `Validation`, service lending checks and console error handling |
| Persistence | `TextLibraryStore` uses UTF-8 TSV, try-with-resources and temporary-file replacement |
| Design pattern | Strategy: `CatalogueOrder`, `TitleOrder`, `LoanPeriodOrder`, `LibraryService`, `ConsoleApp` |
| Tests | Ten JUnit 5 test methods in `LibraryTest`; dependency-free CLI smoke test |
| Build | Maven `pom.xml`; executable JAR manifest |

## Design pattern: Strategy

`LibraryService.catalogue()` accepts a `CatalogueOrder` strategy instead of hardcoding a sorting rule. `ConsoleApp` supplies `TitleOrder` or `LoanPeriodOrder` based on menu input. The comparator changes at runtime, while the catalogue service remains unchanged. See the [class diagram](docs/class-diagram.svg) and [design notes](docs/design.md).

## Project structure

```text
src/main/java/org/campuslibrary/
    Main.java          Application entry point
    domain/            Items, members, loans and validation
    service/           Lending rules and sorting strategies
    persistence/       Text file reader and writer
    ui/                Interactive console
src/test/java/         JUnit tests
docs/                  UML, design notes, user stories and verification
scripts/               Dependency-free smoke test
pom.xml                Maven build configuration
```

## Limitations and evaluation

Single local operator; no login, loan history, fines, renewals or reservations. Data is stored unencrypted locally. See [design decisions](docs/design.md) and [verification results](docs/verification.md). To evaluate, run `mvn clean verify`, perform the sample usage, restart, and compare the resulting behaviour against the [user stories](docs/user-stories.md).

License: [MIT](LICENSE). See [release notes](docs/release-notes.md) and [submission guide](docs/submission.md).
