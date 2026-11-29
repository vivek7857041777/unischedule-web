@echo off
cd /d "%~dp0"
set WEB_DEMO=true
set PORT=8080
java -cp "UniScheduleWeb.jar;lib/*" unischedule.web.WebApp
