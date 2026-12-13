@echo off
cd /d "%~dp0"
java --module-path "%JAVAFX_HOME%\lib" --add-modules javafx.controls -jar build\Graph17.jar
