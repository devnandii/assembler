@echo off
setlocal
set "ROOT=%~dp0"

if not exist "%ROOT%bin\main\Main.class" (
  echo Compilando o montador...
  pushd "%ROOT%src\main\java"
  javac -encoding UTF-8 -d "%ROOT%bin" parser\*.java code\*.java symboltable\*.java main\*.java
  if errorlevel 1 (
    popd
    exit /b 1
  )
  popd
)

java -cp "%ROOT%bin" main.Main %*
exit /b %errorlevel%