@echo off
set "JAVA_HOME=C:\Program Files\Java\jdk-17"
set "PATH=%JAVA_HOME%\bin;%PATH%"
"C:\temp\gradle\gradle-8.4\bin\gradle.bat" assembleDebug
