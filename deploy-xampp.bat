@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"

if not exist "target\doctor-lab.war" (
    echo WAR пока не собран. Сначала запусти build.bat
    exit /b 1
)
if not exist "C:\xampp\tomcat\webapps" (
    echo Папка Tomcat не найдена: C:\xampp\tomcat\webapps
    exit /b 1
)

copy /Y "target\doctor-lab.war" "C:\xampp\tomcat\webapps\doctor-lab.war"
if errorlevel 1 exit /b 1

echo.
echo WAR скопирован в C:\xampp\tomcat\webapps.
echo Запусти MySQL и Tomcat в XAMPP Control Panel.
echo Открой: http://localhost:8080/doctor-lab/
endlocal
