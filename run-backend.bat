@echo off
echo Setting up Medicine Finder Backend...

REM Check if Maven is installed
where mvn >nul 2>&1
if %errorlevel% neq 0 (
    echo Maven not found. Downloading Maven...
    
    REM Create temp directory
    mkdir temp 2>nul
    
    REM Download Maven
    powershell -Command "Invoke-WebRequest -Uri 'https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip' -OutFile 'temp/maven.zip'"
    
    REM Extract Maven
    powershell -Command "Expand-Archive -Path 'temp/maven.zip' -DestinationPath 'temp' -Force"
    
    REM Set Maven path
    set MAVEN_HOME=%CD%\temp\apache-maven-3.9.6
    set PATH=%MAVEN_HOME%\bin;%PATH%
    
    echo Maven downloaded and configured.
)

echo Building and running backend...
cd backend
mvn spring-boot:run

pause 