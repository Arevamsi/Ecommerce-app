@echo off
echo Compiling E-Commerce Application with MySQL Support...
javac -cp ".;src;mysql-connector-j-9.6.0.jar\mysql-connector-j-9.6.0\mysql-connector-j-9.6.0.jar" src/com/ecommerce/model/*.java src/com/ecommerce/service/*.java src/com/ecommerce/util/*.java src/com/ecommerce/database/*.java src/com/ecommerce/ui/*.java src/com/ecommerce/console/*.java

echo.
echo Starting Login Application...
java -cp ".;src;mysql-connector-j-9.6.0.jar\mysql-connector-j-9.6.0\mysql-connector-j-9.6.0.jar" com.ecommerce.ui.LoginFrame

pause
