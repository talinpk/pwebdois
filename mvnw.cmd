@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper - Windows script
@REM ----------------------------------------------------------------------------

@echo off
if "%HOME%" == "" set "HOME=%HOMEDRIVE%%HOMEPATH%"

set ERROR_CODE=0
if not "%JAVA_HOME%" == "" goto OkJHome
echo Error: JAVA_HOME not set. Set JAVA_HOME to your JDK installation. >&2
set ERROR_CODE=1
goto end
:OkJHome
if exist "%JAVA_HOME%\bin\java.exe" goto init
echo Error: JAVA_HOME is set to an invalid directory. >&2
set ERROR_CODE=1
goto end

:init
set MAVEN_PROJECTBASEDIR=%CD%
set WRAPPER_JAR="%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar"
set WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

set WRAPPER_URL=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar
if exist "%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.properties" (
  for /f "tokens=1,2 delims==" %%A in ("%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.properties") do (
    if "%%A"=="wrapperUrl" set WRAPPER_URL=%%B
  )
)

if not exist %WRAPPER_JAR% (
  echo Downloading Maven Wrapper...
  powershell -Command "& { [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; (New-Object Net.WebClient).DownloadFile('%WRAPPER_URL%', '%WRAPPER_JAR%') }"
)

"%JAVA_HOME%\bin\java.exe" -classpath %WRAPPER_JAR% "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" %WRAPPER_LAUNCHER% %*
set ERROR_CODE=%ERRORLEVEL%

:end
exit /B %ERROR_CODE%
