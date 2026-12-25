@echo off
setlocal
cd /d "%~dp0"

echo ======================================================
echo   BookBridge - Used Book Exchange Portal
echo ======================================================
echo.

where java >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Java JDK 17+ was not found on PATH.
    echo Please install Java 17 or newer and try again.
    pause
    exit /b 1
)

where mvn >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Apache Maven was not found on PATH.
    echo Please install Maven and try again.
    pause
    exit /b 1
)

echo [1/2] Building Java backend with Maven...
call mvn -q -DskipTests package
if errorlevel 1 (
    echo.
    echo [ERROR] Maven build failed. Please check the errors above.
    pause
    exit /b 1
)

echo [2/2] Starting BookBridge server...
echo Tip: Edit config\application.properties if your MySQL password is not empty.
echo.
java -jar target\used-book-exchange-portal-1.0.0.jar

if errorlevel 1 (
    echo.
    echo [ERROR] Application stopped with an error.
    echo Verify MySQL 8 is running and check config\application.properties.
    pause
    exit /b 1
)

endlocal
