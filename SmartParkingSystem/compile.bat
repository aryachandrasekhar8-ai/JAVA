@echo off
setlocal
cd /d "%~dp0"
title Compile Smart Parking System
set "JAVAC_CMD=javac"
set "RESULT=0"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
"%JAVAC_CMD%" -version >nul 2>nul
if errorlevel 1 goto noJdk
if not exist "web\WEB-INF\classes" mkdir "web\WEB-INF\classes"
echo Compiling project source files...
"%JAVAC_CMD%" -encoding UTF-8 -cp "lib\servlet-api.jar" -d "web\WEB-INF\classes" src\com\smartparking\model\*.java src\com\smartparking\exception\*.java src\com\smartparking\util\*.java src\com\smartparking\service\*.java src\com\smartparking\servlet\*.java src\com\smartparking\server\*.java
if errorlevel 1 goto compileFailed
echo [SUCCESS] Compilation completed.
goto done
:noJdk
echo [ERROR] Java Development Kit (JDK) was not found.
echo Install JDK 17 or newer, then reopen this window and run compile.bat again.
echo Download: https://adoptium.net/temurin/releases/?version=17
set "RESULT=1"
goto done
:compileFailed
echo [ERROR] Compilation failed. Review the Java messages above.
set "RESULT=1"
:done
endlocal & exit /b %RESULT%
