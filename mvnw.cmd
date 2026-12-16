@echo off
rem Ejecuta Maven a traves de .mvn\wrapper\maven-wrapper.jar (no requiere Maven instalado).
set "BASEDIR=%~dp0"
if "%BASEDIR:~-1%"=="\" set "BASEDIR=%BASEDIR:~0,-1%"
set "JAVACMD=java"
if defined JAVA_HOME set "JAVACMD=%JAVA_HOME%\bin\java"
"%JAVACMD%" "-Dmaven.multiModuleProjectDirectory=%BASEDIR%" -cp "%BASEDIR%\.mvn\wrapper\maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain %*
