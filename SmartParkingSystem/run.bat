@echo off
setlocal
cd /d "%~dp0"
title Smart Parking Management System
set "JAVA_CMD=java"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
"%JAVA_CMD%" -version >nul 2>nul
if errorlevel 1 goto noJdk
call compile.bat
if errorlevel 1 goto failed

echo.
echo ================================================================
echo   SMART PARKING MANAGEMENT SYSTEM IS READY
echo   The Java server will print the exact browser address below.
echo   Keep this window open while using the application
echo   Press Ctrl+C to stop the server
echo ================================================================
"%JAVA_CMD%" -cp "web\WEB-INF\classes;lib\servlet-api.jar" com.smartparking.server.SmartParkingServer
echo.
echo The server has stopped. If it stopped unexpectedly, check the address printed above.
pause
goto done
:noJdk
echo [ERROR] Java Development Kit (JDK) 17 or newer was not found.
echo Install a JDK and set JAVA_HOME, then run this file again.
echo Download: https://adoptium.net/temurin/releases/?version=17
pause
goto done
:failed
echo The project could not be started because compilation failed.
pause
:done
endlocal

