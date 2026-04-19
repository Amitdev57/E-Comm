@echo off
echo Watch Store - MySQL Database Setup
echo ===================================
echo.
echo This script will help you set up MySQL for the Watch Store application.
echo.
echo Prerequisites:
echo 1. MySQL must be installed on your system
echo 2. MySQL service should be running
echo.
echo Steps:
echo 1. Start MySQL service (if not already running)
echo 2. Create the watchstore database
echo 3. Set up the database user
echo.
pause

echo.
echo Attempting to connect to MySQL...
echo Please enter your MySQL root password when prompted.
echo.

mysql -u root -p -e "
CREATE DATABASE IF NOT EXISTS watchstore;
USE watchstore;
SHOW DATABASES;
"

if %errorlevel% equ 0 (
    echo.
    echo SUCCESS: Database 'watchstore' created successfully!
    echo.
    echo The application is now configured to use MySQL.
    echo You can start the application with: mvn spring-boot:run
    echo.
    echo To view user data after registration, run: mysql -u root -p watchstore < view-users.sql
) else (
    echo.
    echo ERROR: Failed to create database.
    echo Please make sure MySQL is installed and running.
    echo Also check that you're using the correct root password.
)

echo.
pause