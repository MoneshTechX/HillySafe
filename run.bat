@echo off
setlocal
cd /d "%~dp0"
where java >nul 2>nul
if errorlevel 1 (
  echo Java 21 or newer is required. Install a JDK, then run this file again.
  pause
  exit /b 1
)
echo Starting HillySafe...
echo When the server is ready, open http://localhost:8080 in your browser.
echo Keep this window open while using the website.
echo.
java backend\HillySafeServer.java
pause
