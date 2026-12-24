@echo off
REM Auto-pull for falfmods-intellij
REM Put this in your Startup folder (shell:startup) to run at login

:loop
cd /d "C:\Users\jimco\OneDrive\Documents\GitHub\falfmods-intellij-fresh"
git fetch origin
git pull origin main
timeout /t 60 /nobreak >nul
goto loop
