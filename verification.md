# Verification record

Executed in the preparation environment using OpenJDK 21.0.12.1 with `javac --release 17`.

| Check | Result |
|---|---|
| Compile all production Java files | PASS |
| Create book and magazine, register member | PASS |
| Borrow book and reject duplicate loan | PASS |
| Sort by lending period and display availability | PASS |
| Restart and restore active loan | PASS |
| Return item and restart with no active loans | PASS |
| Reject corrupt file without changing it | PASS |
| Maven clean verify / JUnit 5 | NOT RUN: Maven not installed, Maven Central unavailable |

Reproduce the executed checks with `bash scripts/smoke-test.sh`. JUnit source contains ten tests; run `mvn clean verify` on a machine with Maven and dependency access before submission. Do not describe the JUnit tests as passed until they have actually executed.
