@echo off
if not exist out mkdir out
javac -encoding UTF-8 -d out src\com\cinebook\model\*.java src\com\cinebook\*.java
if %errorlevel% neq 0 pause & exit /b %errorlevel%
java -cp out com.cinebook.Main
