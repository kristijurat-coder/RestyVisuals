@echo off
chcp 65001 >nul
cd /d "%~dp0"
call gradlew.bat build > build-log.txt 2>&1
if errorlevel 1 (echo ОШИБКА. Пришли файл build-log.txt) else (echo ГОТОВО. Мод лежит в build\libs)
pause
