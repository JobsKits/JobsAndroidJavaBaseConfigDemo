@echo off
rem Double-click for the menu. With arguments, forward the Fastlane request and exit.
setlocal EnableExtensions DisableDelayedExpansion
set "jobs_pause="
set "ERRORLEVEL="
if "%~1"=="" if not defined CI set "jobs_pause=1"
set "jobs_script=%~dpn0.ps1"
set "jobs_engine=%SystemRoot%\System32\WindowsPowerShell\v1.0\powershell.exe"
if exist "%SystemRoot%\Sysnative\WindowsPowerShell\v1.0\powershell.exe" set "jobs_engine=%SystemRoot%\Sysnative\WindowsPowerShell\v1.0\powershell.exe"
if not exist "%jobs_script%" goto missing_script
if not exist "%jobs_engine%" goto missing_engine
rem Only relax the unconfigured Windows client default in this child process.
set "jobs_policy="
"%jobs_engine%" -NoLogo -NoProfile -NonInteractive -Command "$ErrorActionPreference='Stop'; if ((Get-ExecutionPolicy) -eq 'Restricted' -and -not (Get-ExecutionPolicy -List | Where-Object { $_.ExecutionPolicy -ne 'Undefined' })) { exit 12 }; exit 0"
if "%errorlevel%"=="12" set "jobs_policy=-ExecutionPolicy RemoteSigned"
if not defined jobs_policy if errorlevel 1 goto policy_error
"%jobs_engine%" -NoLogo -NoProfile %jobs_policy% -File "%jobs_script%" %*
set "jobs_code=%errorlevel%"
goto finish
:policy_error
>&2 echo Unable to verify PowerShell execution policy. Check Get-ExecutionPolicy -List.
set "jobs_code=69"
goto finish
:missing_script
>&2 echo The matching PowerShell script is missing. Keep both files together.
set "jobs_code=66"
goto finish
:missing_engine
>&2 echo Windows PowerShell is unavailable.
set "jobs_code=69"
:finish
if defined jobs_pause if not "%jobs_code%"=="130" pause
endlocal & exit /b %jobs_code%
