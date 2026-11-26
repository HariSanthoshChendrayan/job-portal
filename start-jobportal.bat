@echo off
title JobPortal Pro Application
cd /d "%~dp0"
echo ========================================================
echo Starting JobPortal Pro Application on http://localhost:8080
echo ========================================================
"C:\Program Files\Java\jdk-21.0.11\bin\java.exe" -jar target\job-portal-application-1.0.0.jar
pause
