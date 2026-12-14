@echo off
chcp 936 >nul
setlocal EnableExtensions
title 停止校园失物招领平台相关服务

echo ============================================================
echo   停止项目(8080) 与 MySQL(3306)
echo ============================================================
echo.

call :KILL 8080 "项目 Spring Boot"
call :KILL 3306 "MySQL"

echo.
echo 已尝试停止以上服务，可再次双击 run.cmd 重新启动。
echo.
pause
endlocal
exit /b 0

:KILL
set "PID="
for /f "tokens=5" %%p in ('netstat -ano ^| findstr /r /c:":%~1 .*LISTENING"') do set "PID=%%p"
if not defined PID (
    echo [提示] 端口 %~1 未被占用，%~2 未在运行。
    exit /b 0
)
echo [停止] %~2  ^(端口 %~1, PID %PID%^)
taskkill /F /PID %PID% >nul 2>&1
ping -n 3 127.0.0.1 >nul
rem 以端口是否释放作为判断依据，比 taskkill 的返回码更可靠
netstat -ano | findstr /r /c:":%~1 .*LISTENING" >nul
if errorlevel 1 (
    echo [完成] %~2 已停止
) else (
    echo [警告] %~2 仍在运行，请手动关闭它的窗口；仍不行时以管理员身份运行本脚本。
)
exit /b 0