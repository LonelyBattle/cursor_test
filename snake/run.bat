@echo off
setlocal
set SRC_DIR=src
set BIN_DIR=bin

if not exist "%BIN_DIR%" mkdir "%BIN_DIR%"

rem Compile
javac -encoding UTF-8 -d "%BIN_DIR%" -sourcepath "%SRC_DIR%" %SRC_DIR%\snake\*.java
if errorlevel 1 (
	echo Compile failed.
	exit /b 1
)

rem Run
pushd "%BIN_DIR%"
java snake.Game
popd

endlocal 