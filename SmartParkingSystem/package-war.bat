@echo off
setlocal
cd /d "%~dp0"
title Package SmartParkingSystem.war
set "JAR_CMD=jar"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\jar.exe" set "JAR_CMD=%JAVA_HOME%\bin\jar.exe"
call compile.bat
if errorlevel 1 goto failed
"%JAR_CMD%" --version >nul 2>nul
if errorlevel 1 goto missingJar
if exist "SmartParkingSystem.war" del "SmartParkingSystem.war"
"%JAR_CMD%" -cf "SmartParkingSystem.war" -C "web" .
if errorlevel 1 goto failed
echo [SUCCESS] Created %cd%\SmartParkingSystem.war
pause
goto done
:missingJar
echo [ERROR] The JDK jar tool was not found. Install JDK 17 or newer.
pause
goto done
:failed
echo [ERROR] WAR packaging failed. Review the messages above.
pause
:done
endlocal
