@echo off
rem Lance Maths11 sans garder de fenetre de terminal ouverte.
rem   run-windows.bat [profil.mts]            la fenetre se ferme des que Maths11 est lance
rem   run-windows.bat --console [profil.mts]  la fenetre reste ouverte et affiche les messages (depannage)
rem Dans le dossier portable Windows, Maths11.exe fait la meme chose sans aucune fenetre de terminal.
rem Les messages de Maths11 sont aussi enregistres dans Maths11\maths11.log, dans le dossier de l'utilisateur.
setlocal
cd /d "%~dp0"

set "CONSOLE=0"
set "PROFIL=%~1"
if /i "%~1"=="--console" set "CONSOLE=1"
if /i "%~1"=="--console" set "PROFIL=%~2"
if "%MATHS11_CONSOLE%"=="1" set "CONSOLE=1"

if not exist "%~dp0Maths11.jar" goto sansjar

set "JAVA_DIR=%~dp0runtime\bin\"
if exist "%JAVA_DIR%javaw.exe" goto lancer
set "JAVA_DIR="
where javaw >nul 2>nul
if errorlevel 1 goto sansjava

:lancer
if "%CONSOLE%"=="1" goto console
if defined PROFIL goto lancerprofil
start "" "%JAVA_DIR%javaw.exe" -Dfile.encoding=UTF-8 -jar "%~dp0Maths11.jar"
exit /b 0

:lancerprofil
start "" "%JAVA_DIR%javaw.exe" -Dfile.encoding=UTF-8 -jar "%~dp0Maths11.jar" "%PROFIL%"
exit /b 0

:console
title Maths11 - depannage
echo Lancement de Maths11. Les messages et les erreurs restent affiches dans cette fenetre.
if defined PROFIL goto consoleprofil
"%JAVA_DIR%java.exe" -Dfile.encoding=UTF-8 -jar "%~dp0Maths11.jar"
goto finconsole

:consoleprofil
"%JAVA_DIR%java.exe" -Dfile.encoding=UTF-8 -jar "%~dp0Maths11.jar" "%PROFIL%"

:finconsole
set "EXITCODE=%ERRORLEVEL%"
if not "%EXITCODE%"=="0" echo Maths11 s'est ferme avec le code d'erreur %EXITCODE%.
echo.
echo Ferme cette fenetre en appuyant sur une touche.
pause >nul
exit /b %EXITCODE%

:sansjar
echo ERREUR : Maths11.jar est introuvable.
echo Extrais tous les fichiers de l'archive dans un dossier, puis relance Maths11.
echo Dossier attendu :
echo "%~dp0"
pause
exit /b 2

:sansjava
echo ERREUR : Java est introuvable et aucun runtime portable n'est present.
echo Utilise l'artefact Maths11-portable-Windows, qui contient son propre runtime.
echo Si tu as deja cet artefact, extrais tous ses fichiers ensemble avant de lancer Maths11.
pause
exit /b 3
