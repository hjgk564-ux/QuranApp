@echo off
cd /d "%~dp0"
set OUT=app\src\main\assets\audio
if not exist %OUT% mkdir %OUT%
for /L %%i in (67,1,114) do call :one %%i
echo Done
pause
exit /b
:one
set N=00%1
set N=%N:~-3%
ffmpeg -y -i "https://server8.mp3quran.net/afs/%N%.mp3" -vn -ac 1 -c:a libopus -b:a 48k %OUT%\%N%.ogg
if errorlevel 1 (del %OUT%\%N%.ogg 2>nul & echo FAILED %N%)
exit /b
