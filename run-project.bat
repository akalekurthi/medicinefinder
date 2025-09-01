@echo off
echo ========================================
echo Medicine Availability & Pharmacy Finder
echo ========================================
echo.

REM Check if Java is installed
where java >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 17 or higher
    pause
    exit /b 1
)

REM Check if Node.js is installed
where node >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Node.js is not installed or not in PATH
    echo Please install Node.js from https://nodejs.org/
    pause
    exit /b 1
)

echo Prerequisites check passed!
echo.

REM Check if Maven is installed
where mvn >nul 2>&1
if %errorlevel% neq 0 (
    echo Maven not found. Setting up Maven...
    
    REM Create temp directory
    mkdir temp 2>nul
    
    REM Download Maven
    echo Downloading Maven...
    powershell -Command "Invoke-WebRequest -Uri 'https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip' -OutFile 'temp/maven.zip'"
    
    REM Extract Maven
    echo Extracting Maven...
    powershell -Command "Expand-Archive -Path 'temp/maven.zip' -DestinationPath 'temp' -Force"
    
    REM Set Maven path
    set MAVEN_HOME=%CD%\temp\apache-maven-3.9.6
    set PATH=%MAVEN_HOME%\bin;%PATH%
    
    echo Maven setup complete!
)

echo.
echo Starting the application...
echo.

REM Start backend in a new window
echo Starting Backend Server...
start "Medicine Finder Backend" cmd /k "cd backend && mvn spring-boot:run"

REM Wait a moment for backend to start
timeout /t 10 /nobreak >nul

REM Start frontend in a new window
echo Starting Frontend Server...
start "Medicine Finder Frontend" cmd /k "cd frontend && npm install && npm start"

echo.
echo ========================================
echo Application is starting up!
echo ========================================
echo Backend will be available at: http://localhost:8080
echo Frontend will be available at: http://localhost:3000
echo.
echo Please wait for both servers to fully start...
echo.
echo The application will be available at:
echo Backend: http://localhost:8080
echo Frontend: http://localhost:3000
echo H2 Database Console: http://localhost:8080/api/h2-console
echo.
echo Test credentials:
echo Admin: admin@medicinefinder.com / admin123
echo Pharmacy: pharmacy@test.com / pharmacy123
echo User: user@test.com / user123
echo.
echo Press Ctrl+C to stop the servers 