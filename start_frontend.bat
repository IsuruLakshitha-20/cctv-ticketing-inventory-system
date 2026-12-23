@echo off
setlocal
title Lumina Frontend Client

echo ============================================================
echo   Lumina React 19 Frontend Client Runner
echo   Vite + Tailwind CSS
echo ============================================================
echo.

cd "%~dp0frontend"
echo Starting development server on http://localhost:5173...
echo.
npm run dev

pause
