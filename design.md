# Design notes

## Problem statement
A campus librarian needs to record catalogue items and members, lend items without duplicate active loans, and see when an item is due. A paper register makes it difficult to check availability or restore a consistent list after closing. The application keeps the catalogue, members and active loans in one local file and provides a console workflow for everyday lending.

## Object model
`LibraryItem` is an abstract parent of `Book` and `Magazine`. It defines the item ID, title and the loan-period contract. The subclasses implement 14- and 7-day loans respectively. `Loan` refers to exactly one item and one member, computes its due date via runtime dispatch, and exposes overdue status. A member may have zero or more active loans; an item may have zero or one. `LibraryService` manages zero or more items, members and active loans; only the service creates and removes its active loan entries. Collections are not exposed for mutation.

The [class diagram](class-diagram.svg) shows the main classes. Its [Graphviz source](class-diagram.dot) can be edited and rendered using `dot -Tsvg docs/class-diagram.dot -o docs/class-diagram.svg`. The diagram omits utility `Validation`, standard-library classes, and private UI helper methods for readability. Multiplicities refer to the live service model, not historical loans.

## Strategy pattern
- Strategy: `CatalogueOrder` specifies a comparator for items.
- Concrete strategies: `TitleOrder` sorts alphabetically, ignoring case; `LoanPeriodOrder` sorts by shortest lending period. Both break ties by item ID.
- Context: `LibraryService.catalogue(CatalogueOrder)` copies its collection and sorts it using the supplied strategy.
- Client: `ConsoleApp` selects the strategy from the user's menu choice.

The pattern lets the librarian switch sorting rules at runtime. Another order (for example, by item type) can be added by implementing the interface without changing the service's sorting logic. The two item subclasses are a separate use of runtime polymorphism: `Loan` calls `item.loanDays()` without testing its concrete class.

## Design decisions and limitations
- Java 17 and Maven, with no runtime libraries. A console interface is enough for one lending desk.
- IDs are case-insensitive and normalized to uppercase. Text fields are nonblank and cannot contain control characters (including TSV delimiters).
- A UTF-8 versioned TSV file stores items first, members next, then active loans. Startup rejects invalid records instead of silently discarding data. Writes use a temporary sibling file and atomic replacement when supported. If atomic moves are unavailable, replacement is non-atomic. There is no backup or file locking.
- Loan periods are calendar days; no fines, renewals, reservations, holidays or borrower-specific limits. Return removes the active loan; no loan history is retained. The due date is recomputed from the stored borrow date and fixed type policy, so changing these policies would require a storage migration to preserve existing due dates.
- The application supports one operator/process and one local storage file. No authentication, GUI, network database, deletion or update of item/member records, or simultaneous editing.
- Failed saves leave changes in memory for retry. Abrupt termination before a successful save can lose pending changes.
- An injected `Clock` makes date logic testable. No unit test framework is needed for the shell smoke test; JUnit 5 is configured separately.
