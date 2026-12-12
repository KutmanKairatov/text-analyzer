@echo off
rem Compile and run the Text Analyzer from the project root (Windows).
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt && java -cp out textanalyzer.Main %*
