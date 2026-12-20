@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"

set "JDK17=C:\Projects\my-app\.tools\jdk-17.0.21+9"
set "MAVEN_HOME_DIR=C:\Projects\my-app\.tools\apache-maven-3.9.9"
if not exist "%JDK17%\bin\java.exe" (
    echo JDK 17 не найден: %JDK17%
    echo Исправь путь JDK17 в build.bat.
    exit /b 1
)
if not exist "%MAVEN_HOME_DIR%\bin\mvn.cmd" (
    echo Maven не найден: %MAVEN_HOME_DIR%
    echo Исправь путь в build.bat.
    exit /b 1
)

set "JAVA_HOME=%JDK17%"
set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME_DIR%\bin;%PATH%"

call mvn -version
if errorlevel 1 exit /b 1
call mvn clean package
if errorlevel 1 exit /b 1

echo.
echo Готово: %CD%\target\doctor-lab.war
endlocal
