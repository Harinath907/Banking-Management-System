
@echo off
cd /d "%~dp0"

set "JDK=C:\Users\reddy\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.10002-hotspot\bin"
set "FX=C:\Users\reddy\Downloads\openjfx-21.0.13.1_windows-x64_bin-sdk (1)\javafx-sdk-21.0.13.1\lib"

"%JDK%\javac.exe" --module-path "%FX%" --add-modules javafx.controls BankAccount.java BankTransaction.java BankFileHandler.java BankingApp.java

if errorlevel 1 (
    echo.
    echo Compilation failed. Check the errors above.
    pause
    exit /b 1
)

"%JDK%\java.exe" --module-path "%FX%" --add-modules javafx.controls BankingApp
pause
