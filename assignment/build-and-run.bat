@echo off
echo ========================================
echo Payment Orchestration System
echo Building with Gradle...
echo ========================================
echo.

echo Step 1: Building the project...
call gradlew.bat clean build -x test
echo.

if %ERRORLEVEL% neq 0 (
    echo Build failed! Please check the error messages above.
    pause
    exit /b 1
)

echo ========================================
echo Build successful!
echo Starting application...
echo ========================================
echo.
echo Access Swagger UI at:
echo http://localhost:8080/swagger-ui/index.html
echo.
echo Access H2 Console at:
echo http://localhost:8080/h2-console
echo.
echo Press Ctrl+C to stop the application
echo ========================================
echo.

call gradlew.bat bootRun
