@echo off
setlocal
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
  echo JDK 17 or newer is required. Install a JDK and reopen this window.
  pause
  exit /b 1
)
if not exist target\classes mkdir target\classes
dir /s /b src\main\java\*.java > target\sources.txt
javac -encoding UTF-8 -d target\classes @target\sources.txt
if errorlevel 1 (
  echo Build failed. Check the messages above.
  pause
  exit /b 1
)
java -cp target\classes hotelhub.Main
pause
