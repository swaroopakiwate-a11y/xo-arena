@echo off
setlocal

if not defined JAVA_HOME (
    if exist "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot\bin\java.exe" (
        set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot"
    )
)

if not defined MAVEN_HOME (
    if exist "%LOCALAPPDATA%\Programs\Apache\apache-maven-3.9.16\bin\mvn.cmd" (
        set "MAVEN_HOME=%LOCALAPPDATA%\Programs\Apache\apache-maven-3.9.16"
    )
)

if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
if defined MAVEN_HOME set "PATH=%MAVEN_HOME%\bin;%PATH%"

echo Starting XO Arena on http://localhost:8080 ...
call mvn spring-boot:run
