@echo off
setlocal
chcp 65001 >nul
set PYTHONUTF8=1
where py >nul 2>nul
if errorlevel 1 goto use_python
py -3 -X utf8 "%~dp0build_private.py" %*
goto result
:use_python
python -X utf8 "%~dp0build_private.py" %*
:result
if not errorlevel 1 exit /b 0
echo 构建或校验失败。请检查 Python 3、JDK 17 和原始 JAR 路径，再查看 local-original-assets 中当前版本目录下的 build.log。
exit /b 1
