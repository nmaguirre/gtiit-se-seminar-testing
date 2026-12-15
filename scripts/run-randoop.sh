#!/usr/bin/env bash
# Generates JUnit tests for Cell and Board with Randoop, in src/randoop/java (package
# randoopTests). Run them with:  mvn test -Prandoop
#
# Usage:  scripts/run-randoop.sh [more Randoop options]
#   SEQUENCES=5000 scripts/run-randoop.sh    build 5000 sequences instead of 2000
#   scripts/run-randoop.sh --randomseed=7    another (reproducible) run
# The settings are in randoop/: classes.txt (classes under test), omit-methods.txt and
# literals.txt. On Windows, run this script from Git Bash or WSL.
set -euo pipefail
cd "$(dirname "$0")/.."

RANDOOP_JAR=lib/randoop-all-4.3.4.jar
if [ ! -f "$RANDOOP_JAR" ]; then
    echo "Randoop is missing: run scripts/get-tools.sh first." >&2
    exit 1
fi

# Java separates classpath entries with ';' on Windows and ':' elsewhere
case "$(uname -s)" in
    MINGW* | MSYS* | CYGWIN*) SEP=';' ;;
    *) SEP=':' ;;
esac

echo "Compiling..."
mvn -q compile

OUT=src/randoop/java
rm -rf "$OUT/randoopTests"
echo "Running Randoop (${SEQUENCES:-2000} sequences)..."
java -cp "target/classes${SEP}${RANDOOP_JAR}" randoop.main.Main gentests \
    --classlist=randoop/classes.txt \
    --omit-methods-file=randoop/omit-methods.txt \
    --literals-file=randoop/literals.txt \
    --generated-limit="${SEQUENCES:-2000}" \
    --junit-output-dir="$OUT" \
    --junit-package-name=randoopTests \
    "$@"
# Randoop leaves an empty folder named after the test package behind
rmdir randoopTests 2> /dev/null || true

echo
echo "Generated tests:"
ls "$OUT/randoopTests"
echo
echo "ErrorTest*: tests that violate a contract or repOK(); each one is worth investigating."
echo "RegressionTest*: tests that record what the code does now."
echo "Run them with:  mvn test -Prandoop"
