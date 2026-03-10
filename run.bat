@echo off
echo ============================================
echo Low-Cost Safe Autonomous Navigation System
echo Using Swarm Intelligence
echo ============================================
echo.

REM Compile the Java files
echo Compiling...
javac Main.java MainWindow.java NavigationPanel.java

if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!
echo.
echo Starting application...
echo.

REM Run the application
java Main

pause

