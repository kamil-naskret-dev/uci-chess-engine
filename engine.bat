@echo off
cd /d "%~dp0"
javac -d out src\com\example\chess\board\*.java src\com\example\chess\moves\*.java src\com\example\chess\rules\*.java src\com\example\chess\uci\*.java src\com\example\chess\Main.java 2>nul
java -cp out com.example.chess.Main
