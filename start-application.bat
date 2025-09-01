@echo off
echo ========================================
echo Medicine Availability & Pharmacy Finder
echo ========================================
echo.

REM Set up Maven if not available
if not exist "temp\apache-maven-3.9.6\bin\mvn.cmd" (
    echo Setting up Maven...
    mkdir temp 2>nul
    powershell -Command "Invoke-WebRequest -Uri 'https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip' -OutFile 'temp/maven.zip'"
    powershell -Command "Expand-Archive -Path 'temp/maven.zip' -DestinationPath 'temp' -Force"
)

set MAVEN_HOME=%CD%\temp\apache-maven-3.9.6
set PATH=%MAVEN_HOME%\bin;%PATH%

REM Create application.properties if it doesn't exist
if not exist "backend\src\main\resources\application.properties" (
    echo Creating application.properties...
    (
        echo # Database Configuration
        echo spring.datasource.url=jdbc:h2:mem:testdb
        echo spring.datasource.driverClassName=org.h2.Driver
        echo spring.datasource.username=sa
        echo spring.datasource.password=
        echo spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
        echo spring.jpa.hibernate.ddl-auto=create-drop
        echo spring.h2.console.enabled=true
        echo server.port=8080
        echo jwt.secret=your_jwt_secret_key_here_make_it_long_and_secure
        echo jwt.expiration=86400000
    ) > backend\src\main\resources\application.properties
)

echo.
echo ========================================
echo COMPLETE WEB LINKS
echo ========================================
echo.
echo 🌐 MAIN APPLICATION: http://localhost:3000
echo 🔧 BACKEND API: http://localhost:8080
echo 🗄️  DATABASE CONSOLE: http://localhost:8080/h2-console
echo.
echo 📋 API ENDPOINTS:
echo    • Authentication: http://localhost:8080/api/auth
echo    • Medicines: http://localhost:8080/api/medicines
echo    • Pharmacy Finder: http://localhost:8080/api/pharmacy-finder
echo    • SOS System: http://localhost:8080/api/sos
echo    • Stock Management: http://localhost:8080/api/stocks
echo.
echo ========================================
echo Starting Backend Server...
echo ========================================

REM Start backend
cd backend
start "Medicine Finder Backend" cmd /k "mvn spring-boot:run"

echo Backend starting... Please wait 30 seconds for it to fully start.
timeout /t 30 /nobreak >nul

echo.
echo ========================================
echo Starting Frontend Server...
echo ========================================

REM Start frontend
cd ..\frontend
start "Medicine Finder Frontend" cmd /k "npm install && npm start"

echo.
echo ========================================
echo 🎉 APPLICATION STARTED SUCCESSFULLY!
echo ========================================
echo.
echo 📱 Open your browser and go to:
echo    http://localhost:3000
echo.
echo 🔧 Backend API is available at:
echo    http://localhost:8080
echo.
echo 🗄️  Database Console:
echo    http://localhost:8080/h2-console
echo    Username: sa
echo    Password: (leave empty)
echo.
echo ⏳ Please wait 1-2 minutes for both servers to fully start.
echo.
pause 