# User stories and backlog

The intended user is a campus librarian who operates a single local lending desk.

| ID | User story | Acceptance criteria | Implementation |
|---|---|---|---|
| 1 | As a librarian, I want to register books and magazines so I can maintain a catalogue. | Valid unique item ID and nonblank fields; duplicate rejected. | Implemented |
| 2 | As a librarian, I want to register members so loans have an identifiable borrower. | Unique member ID and name; duplicate rejected. | Implemented |
| 3 | As a librarian, I want to lend an available item to a member. | Existing item and member; no double loan; correct due date by type. | Implemented |
| 4 | As a librarian, I want to return an item. | Active loan removed; item becomes available; unborrowed return rejected. | Implemented |
| 5 | As a librarian, I want to sort the catalogue by title or loan period. | Selecting a different ordering changes results; ties use ID. | Implemented |
| 6 | As a librarian, I want to see active loans and due dates. | Borrower, item, borrow date, due date and overdue status displayed. | Implemented |
| 7 | As a librarian, I want data to survive restarting. | Saved items, members and active loans restored; malformed storage reported. | Implemented |
| 8 | As a maintainer, I want repeatable tests and design documentation. | Automated tests, class diagram, run instructions and limitations available. | Implemented; Maven verification pending |

This is a local backlog, not evidence of hosted GitHub/GitLab issues. Create the corresponding issues on the hosted repository and link them to the relevant work. Do not imply that they were created before development.
