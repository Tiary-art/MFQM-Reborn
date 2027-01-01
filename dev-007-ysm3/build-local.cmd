@echo off
setlocal
if not exist "%~f1" exit /b 1
set "SNAP=%~f1"
cd /d "%~dp0.." || exit /b 1
set "OUT=%CD%\local-original-assets\dev007ysm3"
set "RES=%OUT%\resources"
if not exist "%OUT%" mkdir "%OUT%"
if "%~2"=="" goto public
if not exist "%~f2" exit /b 2
python -X utf8 docs\phase9\tools\asset_pipeline.py --jar "%~f2" --output "%RES%" --r2a || exit /b 3
python -X utf8 docs\phase9\tools\asset_pipeline.py --jar "%~f2" --output "%RES%" --r2a --verify || exit /b 4
set "EDITION=private-local"
pushd forge-1.20.1
call gradlew.bat -I ..\dev-006\init.gradle -I ..\dev-007-ysm3\init.gradle clean jar "-PysmJar=%SNAP%" "-PmfqmOriginalAssets=%RES%" || exit /b 5
goto collect
:public
set "EDITION=public"
pushd forge-1.20.1
call gradlew.bat -I ..\dev-006\init.gradle -I ..\dev-007-ysm3\init.gradle clean jar "-PysmJar=%SNAP%" || exit /b 5
:collect
for %%J in (build\libs\*experiment007ysm3.jar) do copy /Y "%%J" "%OUT%\mfqm-dev007-ysm3-%EDITION%.jar" || exit /b 6
popd
certutil -hashfile "%OUT%\mfqm-dev007-ysm3-%EDITION%.jar" SHA256
