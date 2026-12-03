@echo off
set ROOT=D:\2027\KTPM\detai
REM === SUA 2 DONG DUOI CHO DUNG MAY BAN ===
REM JAVA_HOME: thu muc JDK 22 co san (xem buoc 2 ben duoi)
set JAVA_HOME=C:\Program Files\Java\jdk-22
REM MAVEN_HOME: Maven co san, hoac %ROOT%\.tools\maven neu ban tai ban zip
set MAVEN_HOME=%ROOT%\.tools\maven
REM ==========================================
set MAVEN_OPTS=-Dmaven.repo.local=%ROOT%\.tools\m2-repo
set TEMP=%ROOT%\.tools\tmp
set TMP=%ROOT%\.tools\tmp
set PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%
cd /d %ROOT%
echo Moi truong du an da san sang. JAVA_HOME=%JAVA_HOME%
