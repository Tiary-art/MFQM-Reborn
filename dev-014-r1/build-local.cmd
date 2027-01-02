@echo off
setlocal
cd /d "%~dp0.." || exit /b 1
set "OUT=%CD%\local-original-assets\dev014r1"
set "RES=%OUT%\resources"
if not exist "%OUT%" mkdir "%OUT%"
if "%~1"=="" goto public
if not exist "%~f1" exit /b 2
python -X utf8 docs\phase9\tools\asset_pipeline.py --jar "%~f1" --output "%RES%" --r2a --dev012 || exit /b 3
python -X utf8 docs\phase9\tools\asset_pipeline.py --jar "%~f1" --output "%RES%" --r2a --dev012 --verify || exit /b 4
set "EDITION=private-local"
pushd forge-1.20.1
call gradlew.bat -I ..\dev-006\init.gradle -I ..\dev-007-pair\init.gradle -I ..\dev-009-r5\init.gradle clean jar "-PmfqmOriginalAssets=%RES%" || exit /b 5
goto collect
:public
set "EDITION=public"
pushd forge-1.20.1
call gradlew.bat -I ..\dev-006\init.gradle -I ..\dev-007-pair\init.gradle -I ..\dev-009-r5\init.gradle clean jar || exit /b 5
:collect
for %%J in (build\libs\*experiment007pair.jar) do copy /Y "%%J" "%OUT%\mfqm-dev014r1-%EDITION%.jar" || exit /b 6
popd
certutil -hashfile "%OUT%\mfqm-dev014r1-%EDITION%.jar" SHA256
