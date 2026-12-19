@echo off
setlocal
cd /d "%~dp0"
set "TOOLS=%~dp0.tools"
if not exist "%TOOLS%" mkdir "%TOOLS%"

if not exist "%TOOLS%\jdk\bin\java.exe" (
  echo [1/3] Java 25 downloaden, even geduld...
  powershell -NoProfile -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://api.adoptium.net/v3/binary/latest/25/ga/windows/x64/jdk/hotspot/normal/eclipse' -OutFile '%TOOLS%\jdk.zip'"
  powershell -NoProfile -Command "Expand-Archive '%TOOLS%\jdk.zip' '%TOOLS%\jdk_tmp' -Force"
  for /d %%D in ("%TOOLS%\jdk_tmp\*") do move "%%D" "%TOOLS%\jdk" >nul
  rmdir /s /q "%TOOLS%\jdk_tmp"
  del "%TOOLS%\jdk.zip"
)

if not exist "%TOOLS%\gradle\bin\gradle.bat" (
  echo [2/3] Gradle downloaden...
  powershell -NoProfile -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-9.8.0-bin.zip' -OutFile '%TOOLS%\gradle.zip'"
  powershell -NoProfile -Command "Expand-Archive '%TOOLS%\gradle.zip' '%TOOLS%\gradle_tmp' -Force"
  for /d %%D in ("%TOOLS%\gradle_tmp\*") do move "%%D" "%TOOLS%\gradle" >nul
  rmdir /s /q "%TOOLS%\gradle_tmp"
  del "%TOOLS%\gradle.zip"
)

set "JAVA_HOME=%TOOLS%\jdk"
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo [3/3] Mod bouwen (de eerste keer duurt dit enkele minuten)...
call "%TOOLS%\gradle\bin\gradle.bat" build
if errorlevel 1 (
  echo.
  echo BOUWEN MISLUKT. Maak een foto of kopieer de rode foutmelding hierboven en stuur hem naar Claude.
  pause
  exit /b 1
)

copy /y "build\libs\djmod-0.1.0.jar" "%USERPROFILE%\Desktop\djmod-0.1.0.jar" >nul
echo.
echo KLAAR! djmod-0.1.0.jar staat op je bureaublad.
echo Sleep dat bestand in de mods-map van je Modrinth-instance.
pause
