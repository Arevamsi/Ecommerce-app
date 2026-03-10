@echo off
echo Compiling E-Commerce Application...
javac -cp ".;src" src/com/ecommerce/model/*.java src/com/ecommerce/service/*.java src/com/ecommerce/util/*.java src/com/ecommerce/ui/*.java src/com/ecommerce/console/*.java

echo.
echo Starting Console Application...
java -cp ".;src" com.ecommerce.console.ConsoleApp

pause
