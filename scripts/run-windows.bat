@echo off
setlocal
cd /d "%~dp0"
title Maths11 - lancement

if not exist "%~dp0Maths11.jar" (
  echo ERREUR : Maths11.jar est introuvable.
  echo Extrais tous les fichiers de l'archive dans un dossier, puis relance ce fichier.
  echo Dossier attendu : %~dp0
  pause
  exit /b 2
)

if exist "%~dp0runtime\bin\java.exe" (
  set "JAVA_CMD=%~dp0runtime\bin\java.exe"
  echo Runtime Java portable detecte.
) else (
  where java >nul 2>nul
  if errorlevel 1 (
    echo ERREUR : Java est introuvable et aucun runtime portable n'est present.
    echo Utilise l'artefact Maths11-portable-Windows, qui contient son propre runtime.
    echo Si tu as deja cet artefact, extrais tous ses fichiers ensemble avant de lancer ce .bat.
    pause
    exit /b 3
  )
  set "JAVA_CMD=java"
  echo Java du systeme detecte. Pour une version autonome, utilise l'artefact Windows avec runtime inclus.
)

echo Lancement de Maths11... Si une erreur survient, elle restera affichee dans cette fenetre.
"%JAVA_CMD%" -Dfile.encoding=UTF-8 -jar "%~dp0Maths11.jar" %*
set "EXITCODE=%ERRORLEVEL%"
if not "%EXITCODE%"=="0" echo Maths11 s'est ferme avec le code d'erreur %EXITCODE%.
echo.
echo Ferme cette fenetre en appuyant sur une touche.
pause >nul
exit /b %EXITCODE%
