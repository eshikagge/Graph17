@echo off
setlocal
cd /d "%~dp0"
if not defined JAVAFX_HOME (echo Set JAVAFX_HOME to JavaFX SDK directory & exit /b 1)
if not exist "%JAVAFX_HOME%\lib\javafx.controls.jar" (echo JavaFX SDK not found & exit /b 1)
if not exist "lib\log4j-api.jar" (echo Missing lib\log4j-api.jar & exit /b 1)
if not exist "lib\log4j-core.jar" (echo Missing lib\log4j-core.jar & exit /b 1)
if exist build\classes rmdir /s /q build\classes
mkdir build\classes
javac --release 16 -encoding UTF-8 --module-path "%JAVAFX_HOME%\lib" --add-modules javafx.controls -cp "lib/*" -d build\classes src\graph\*.java
if errorlevel 1 exit /b 1
copy /y resources\log4j2.xml build\classes\ >nul
(echo Main-Class: graph.Launcher& echo Class-Path: ../lib/log4j-api.jar ../lib/log4j-core.jar& echo.) > build\MANIFEST.MF
jar cfm build\Graph17.jar build\MANIFEST.MF -C build\classes .
if errorlevel 1 exit /b 1
javadoc -quiet -private -encoding UTF-8 -docencoding UTF-8 -charset UTF-8 --release 16 --module-path "%JAVAFX_HOME%\lib" --add-modules javafx.controls -classpath "lib/*" -d docs src\graph\*.java
if errorlevel 1 exit /b 1
echo Build complete: build\Graph17.jar
