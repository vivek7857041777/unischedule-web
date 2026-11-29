@echo off
cd /d "%~dp0"
set WEB_DEMO=false
java -cp "UniScheduleWeb.jar;lib/*" unischedule.web.WebApp
