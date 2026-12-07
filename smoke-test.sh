#!/usr/bin/env bash
# Dependency-free end-to-end check: compile with JDK 17+, run the real CLI twice.
set -euo pipefail
cd "$(dirname "$0")/.."
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
mkdir -p "$tmp/classes"
find src/main/java -name '*.java' > "$tmp/sources"
javac --release 17 -encoding UTF-8 -d "$tmp/classes" @"$tmp/sources"
app=(java -cp "$tmp/classes" org.campuslibrary.Main "$tmp/library.tsv")
printf '1\nB1\nAlgorithms\nAuthor\n2\nM1\nScience Weekly\nNovember\n3\nS1\nSam\n5\nB1\nS1\n5\nB1\nS1\n4\n2\n7\n0\n' | "${app[@]}" > "$tmp/first"
grep -q 'Book added.' "$tmp/first"
grep -q 'Magazine added.' "$tmp/first"
grep -q 'Member registered.' "$tmp/first"
grep -q 'Loan recorded. Due:' "$tmp/first"
grep -q 'Item is already on loan: B1' "$tmp/first"
grep -q 'B1 | BOOK | Algorithms | Author | 14 days | ON LOAN' "$tmp/first"
grep -q 'M1 | MAGAZINE | Science Weekly | November | 7 days | AVAILABLE' "$tmp/first"
[[ $(grep -n 'M1 | MAGAZINE' "$tmp/first" | cut -d: -f1) -lt $(grep -n 'B1 | BOOK' "$tmp/first" | cut -d: -f1) ]]
printf '7\n6\nB1\n4\n1\n0\n' | "${app[@]}" > "$tmp/second"
grep -q 'B1 (Algorithms) -> S1 (Sam)' "$tmp/second"
grep -q 'Item returned.' "$tmp/second"
grep -q 'B1 | BOOK | Algorithms | Author | 14 days | AVAILABLE' "$tmp/second"
printf '7\n0\n' | "${app[@]}" > "$tmp/third"
grep -q 'No active loans.' "$tmp/third"
printf 'invalid data\n' > "$tmp/bad.tsv"
if java -cp "$tmp/classes" org.campuslibrary.Main "$tmp/bad.tsv" > "$tmp/bad.log" 2>&1; then
    echo 'FAIL: corrupted file accepted'; exit 1
fi
grep -q 'Could not load library:' "$tmp/bad.log"
grep -qx 'invalid data' "$tmp/bad.tsv"
echo 'PASS: compilation, catalogue, lending, duplicate rejection, sorting, restart, return and corrupt-file handling.'
