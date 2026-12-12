#!/bin/sh
# Compile everything (sources and tests) and run the test suite from the project root.
mkdir -p out && javac -d out $(find src test -name '*.java') && java -cp out textanalyzer.Tests
