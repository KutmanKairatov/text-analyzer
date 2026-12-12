@echo off
rem Compile everything (sources and tests) and run the test suite from the project root (Windows).
if not exist out mkdir out
dir /s /b src\*.java test\*.java > sources.txt
javac -d out @sources.txt && java -cp out textanalyzer.Tests
