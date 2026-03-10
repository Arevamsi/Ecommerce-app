@echo off
echo Setting up MySQL Database for E-Commerce Application...
echo.

echo IMPORTANT: Before running this, make sure:
echo 1. MySQL is installed and running on your system
echo 2. You have a MySQL user with privileges to create databases
echo 3. Update DatabaseConnection.java with your MySQL credentials
echo.

echo Running database setup script...
mysql -u root -p < database_setup.sql

echo.
echo Database setup completed!
echo.
echo Default test users created:
echo - Username: admin, Password: admin123
echo - Username: testuser, Password: user123
echo.

pause
