@echo off
cd /d "%~dp0"
if not exist build mkdir build
if not exist build\classes mkdir build\classes
(for /r src %%f in (*.java) do @echo "%%f") > build\sources.txt
javac --release 21 -d build\classes @build\sources.txt || exit /b 1
jar --create --file UniScheduleWeb.jar --main-class unischedule.web.WebApp -C build\classes .
