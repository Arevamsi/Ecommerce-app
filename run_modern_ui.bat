@echo off
echo Compiling Modern E-Commerce Application with FlatLaf Support...
javac -cp ".;src;mysql-connector-j-9.6.0.jar\mysql-connector-j-9.6.0\mysql-connector-j-9.6.0.jar;flatlaf-3.4.jar" src/com/ecommerce/model/*.java src/com/ecommerce/service/*.java src/com/ecommerce/util/*.java src/com/ecommerce/database/*.java src/com/ecommerce/ui/ModernLoginFrame.java src/com/ecommerce/ui/ModernECommerceGUI.java src/com/ecommerce/console/*.java

echo.
echo Starting Application...
java -cp ".;src;mysql-connector-j-9.6.0.jar\mysql-connector-j-9.6.0\mysql-connector-j-9.6.0.jar;flatlaf-3.4.jar" com.ecommerce.ui.ModernLoginFrame

pause
