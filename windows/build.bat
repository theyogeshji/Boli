@echo off
cd /d "%~dp0"
set CSC=%WINDIR%\Microsoft.NET\Framework64\v4.0.30319\csc.exe
"%CSC%" /nologo /target:winexe /out:Boli.exe /win32icon:boli.ico /r:System.Windows.Forms.dll /r:System.Drawing.dll /r:System.Net.Http.dll /r:System.Security.dll /r:System.Web.Extensions.dll Boli.cs
if errorlevel 1 (echo Build failed. Copy the message above and send it to Claude.) else (echo Done. Boli.exe is ready.)
pause
