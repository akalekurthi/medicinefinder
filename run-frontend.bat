@echo off
echo Setting up Medicine Finder Frontend...

REM Check if Node.js is installed
where node >nul 2>&1
if %errorlevel% neq 0 (
    echo Node.js not found. Please install Node.js from https://nodejs.org/
    pause
    exit /b 1
)

echo Installing frontend dependencies...
cd frontend
npm install

echo Starting frontend development server...
npm start

pause 