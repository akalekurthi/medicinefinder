@echo off
echo ========================================
echo Medicine Availability & Pharmacy Finder
echo Complete Setup and Run Script
echo ========================================
echo.

REM Check if Java is installed
where java >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 17 or higher from: https://adoptium.net/
    pause
    exit /b 1
)

echo Java found: 
java -version
echo.

REM Check if Node.js is installed
where node >nul 2>&1
if %errorlevel% neq 0 (
    echo Node.js not found. Installing Node.js...
    
    REM Download Node.js installer
    echo Downloading Node.js...
    powershell -Command "Invoke-WebRequest -Uri 'https://nodejs.org/dist/v18.19.0/node-v18.19.0-x64.msi' -OutFile 'temp/nodejs-installer.msi'"
    
    REM Install Node.js silently
    echo Installing Node.js...
    msiexec /i temp\nodejs-installer.msi /quiet /norestart
    
    REM Wait for installation
    timeout /t 30 /nobreak >nul
    
    REM Refresh environment variables
    call refreshenv
    
    echo Node.js installation complete!
) else (
    echo Node.js found:
    node --version
)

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
    
    REM Set Maven path for this session
    set MAVEN_HOME=%CD%\temp\apache-maven-3.9.6
    set PATH=%MAVEN_HOME%\bin;%PATH%
    
    echo Maven setup complete!
) else (
    echo Maven found:
    mvn --version
)

echo.
echo ========================================
echo All dependencies are ready!
echo ========================================
echo.

REM Create application.properties if it doesn't exist
if not exist "backend\src\main\resources\application.properties" (
    echo Creating application.properties...
    echo # Database Configuration > backend\src\main\resources\application.properties
    echo spring.datasource.url=jdbc:h2:mem:testdb >> backend\src\main\resources\application.properties
    echo spring.datasource.driverClassName=org.h2.Driver >> backend\src\main\resources\application.properties
    echo spring.datasource.username=sa >> backend\src\main\resources\application.properties
    echo spring.datasource.password= >> backend\src\main\resources\application.properties
    echo spring.jpa.database-platform=org.hibernate.dialect.H2Dialect >> backend\src\main\resources\application.properties
    echo spring.jpa.hibernate.ddl-auto=create-drop >> backend\src\main\resources\application.properties
    echo spring.h2.console.enabled=true >> backend\src\main\resources\application.properties
    echo server.port=8080 >> backend\src\main\resources\application.properties
    echo jwt.secret=your_jwt_secret_key_here_make_it_long_and_secure >> backend\src\main\resources\application.properties
    echo jwt.expiration=86400000 >> backend\src\main\resources\application.properties
)

REM Create package.json if it doesn't exist
if not exist "frontend\package.json" (
    echo Creating package.json...
    echo { > frontend\package.json
    echo   "name": "medicine-finder-frontend", >> frontend\package.json
    echo   "version": "1.0.0", >> frontend\package.json
    echo   "private": true, >> frontend\package.json
    echo   "dependencies": { >> frontend\package.json
    echo     "@emotion/react": "^11.11.1", >> frontend\package.json
    echo     "@emotion/styled": "^11.11.0", >> frontend\package.json
    echo     "@mui/icons-material": "^5.14.19", >> frontend\package.json
    echo     "@mui/material": "^5.14.20", >> frontend\package.json
    echo     "@testing-library/jest-dom": "^5.17.0", >> frontend\package.json
    echo     "@testing-library/react": "^13.4.0", >> frontend\package.json
    echo     "@testing-library/user-event": "^13.5.0", >> frontend\package.json
    echo     "axios": "^1.6.2", >> frontend\package.json
    echo     "react": "^18.2.0", >> frontend\package.json
    echo     "react-dom": "^18.2.0", >> frontend\package.json
    echo     "react-router-dom": "^6.20.1", >> frontend\package.json
    echo     "react-scripts": "5.0.1", >> frontend\package.json
    echo     "web-vitals": "^2.1.4" >> frontend\package.json
    echo   }, >> frontend\package.json
    echo   "scripts": { >> frontend\package.json
    echo     "start": "react-scripts start", >> frontend\package.json
    echo     "build": "react-scripts build", >> frontend\package.json
    echo     "test": "react-scripts test", >> frontend\package.json
    echo     "eject": "react-scripts eject" >> frontend\package.json
    echo   }, >> frontend\package.json
    echo   "eslintConfig": { >> frontend\package.json
    echo     "extends": [ >> frontend\package.json
    echo       "react-app", >> frontend\package.json
    echo       "react-app/jest" >> frontend\package.json
    echo     ] >> frontend\package.json
    echo   }, >> frontend\package.json
    echo   "browserslist": { >> frontend\package.json
    echo     "production": [ >> frontend\package.json
    echo       ">0.2%%", >> frontend\package.json
    echo       "not dead", >> frontend\package.json
    echo       "not op_mini all" >> frontend\package.json
    echo     ], >> frontend\package.json
    echo     "development": [ >> frontend\package.json
    echo       "last 1 chrome version", >> frontend\package.json
    echo       "last 1 firefox version", >> frontend\package.json
    echo       "last 1 safari version" >> frontend\package.json
    echo     ] >> frontend\package.json
    echo   } >> frontend\package.json
    echo } >> frontend\package.json
)

echo.
echo Starting the application...
echo.

REM Start backend in a new window
echo Starting Backend Server...
start "Medicine Finder Backend" cmd /k "cd backend && mvn spring-boot:run"

REM Wait for backend to start
echo Waiting for backend to start...
timeout /t 15 /nobreak >nul

REM Start frontend in a new window
echo Starting Frontend Server...
start "Medicine Finder Frontend" cmd /k "cd frontend && npm install && npm start"

echo.
echo ========================================
echo Application is starting up!
echo ========================================
echo Backend will be available at: http://localhost:8080
echo Frontend will be available at: http://localhost:3000
echo H2 Database Console: http://localhost:8080/h2-console
echo.
echo Please wait for both servers to fully start...
echo.
pause 