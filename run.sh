#!/bin/sh
# Compile and run the Text Analyzer from the project root.
mkdir -p out && javac -d out $(find src -name '*.java') && java -cp out textanalyzer.Main "$@"
