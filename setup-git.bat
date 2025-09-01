@echo off
echo ========================================
echo Medicine Finder - Git Setup Script
echo ========================================
echo.

echo Checking if Git is installed...
git --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Git is not installed!
    echo Please install Git from: https://git-scm.com/download/win
    echo After installation, run this script again.
    pause
    exit /b 1
)

echo Git is installed. Proceeding with setup...
echo.

echo Initializing Git repository...
git init

echo Adding all files to staging...
git add .

echo Creating initial commit...
git commit -m "Initial commit: Medicine Finder application with DSA integration"

echo.
echo ========================================
echo Git repository initialized successfully!
echo ========================================
echo.
echo Next steps:
echo 1. Configure your Git credentials:
echo    git config --global user.name "Your Name"
echo    git config --global user.email "your.email@example.com"
echo.
echo 2. Add your GitHub repository as remote:
echo    git remote add origin https://github.com/YOUR_USERNAME/medicinefinder.git
echo.
echo 3. Push to GitHub:
echo    git push -u origin main
echo.
echo Replace YOUR_USERNAME with your actual GitHub username.
echo.
pause
