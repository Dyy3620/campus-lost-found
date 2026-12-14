@echo off
chcp 936 >nul
setlocal EnableExtensions
title 校园失物招领平台

rem =====================================================================
rem  1. 定位工具链（JDK / Maven / MySQL）
rem =====================================================================
set "TC="
if defined TOOLCHAIN if exist "%TOOLCHAIN%\mysql\bin\mysqld.exe" set "TC=%TOOLCHAIN%"
if not defined TC if exist "%~dp0.toolchain\mysql\bin\mysqld.exe" set "TC=%~dp0.toolchain"
if not defined TC if exist "%~dp0..\.toolchain\mysql\bin\mysqld.exe" set "TC=%~dp0..\.toolchain"
if not defined TC if exist "D:\2\.toolchain\mysql\bin\mysqld.exe" set "TC=D:\2\.toolchain"
if defined TC call :STRIP_TC

set "JAVA="
if defined TC if exist "%TC%\jdk-21\bin\java.exe" set "JAVA=%TC%\jdk-21\bin\java.exe"
if not defined JAVA if exist "%~dp0.toolchain\jdk-21\bin\java.exe" set "JAVA=%~dp0.toolchain\jdk-21\bin\java.exe"
if not defined JAVA if exist "%~dp0..\.toolchain\jdk-21\bin\java.exe" set "JAVA=%~dp0..\.toolchain\jdk-21\bin\java.exe"
if not defined JAVA if exist "D:\2\tools\jdk21\jdk-21.0.13.1+2\bin\java.exe" set "JAVA=D:\2\tools\jdk21\jdk-21.0.13.1+2\bin\java.exe"
if not defined JAVA for /d %%D in ("D:\2\tools\jdk21\jdk-*") do if exist "%%D\bin\java.exe" set "JAVA=%%D\bin\java.exe"
if not defined JAVA if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA=%JAVA_HOME%\bin\java.exe"
if not defined JAVA for %%J in (java.exe) do if not "%%~$PATH:J"=="" set "JAVA=%%~$PATH:J"

set "MVN="
if defined TC if exist "%TC%\apache-maven-3.9.9\bin\mvn.cmd" set "MVN=%TC%\apache-maven-3.9.9\bin\mvn.cmd"
if not defined MVN for %%M in (mvn.cmd) do if not "%%~$PATH:M"=="" set "MVN=%%~$PATH:M"

set "MYSQLCLI="
if defined TC if exist "%TC%\mysql\bin\mysql.exe" set "MYSQLCLI=%TC%\mysql\bin\mysql.exe"
set "PORT=3306"
set "DB_PASS=123456"

set "JAR="
if exist "%~dp0app\campus-lost-found.jar" set "JAR=%~dp0app\campus-lost-found.jar"
if not defined JAR if exist "%~dp0target\campus-lost-found.jar" set "JAR=%~dp0target\campus-lost-found.jar"
if not defined JAR if defined TC if exist "%TC%\app\campus-lost-found.jar" set "JAR=%TC%\app\campus-lost-found.jar"

set "MOFF="
if defined TC if exist "%TC%\.offline" set "MOFF=-o"
set "MSET="
if defined TC if exist "%TC%\settings.xml" set "MSET=-s %TC%\settings.xml"
if defined TC if exist "%TC%\settings.template.xml" (
    set "DSH_TC=%TC%"
    powershell -NoProfile -Command "$t=[IO.File]::ReadAllText($env:DSH_TC+'\settings.template.xml');[IO.File]::WriteAllText($env:DSH_TC+'\settings.xml',$t.Replace('__TOOLCHAIN__',$env:DSH_TC))" 2>nul
)

echo ============================================================
echo   校园失物招领平台
if defined TC (
    echo   工具链: %TC%
) else (
    echo   工具链: 未找到，使用内存数据库演示模式
)
echo ============================================================
echo.

if not defined JAVA (
    echo [错误] 找不到 JDK 21，请安装 JDK 21 或设置 JAVA_HOME。
    goto :HOLD
)
echo [1/4] JDK 就绪

rem =====================================================================
rem  2. 找一个可写目录（MySQL 的数据/临时文件需要落盘）
rem =====================================================================
set "WROOT="
call :TRYROOT "%TC%"
call :TRYROOT "%~dp0."
call :TRYROOT "%LOCALAPPDATA%\campus-lost-found"
call :TRYROOT "%TEMP%\campus-lost-found"
call :TRYROOT "D:\2\campus-data"

if not defined WROOT goto :DEMO_MODE
if defined DSH_FORCE_DEMO goto :DEMO_MODE
if not defined TC goto :DEMO_MODE
if not defined MYSQLCLI goto :DEMO_MODE
if not exist "%TC%\mysql\bin\mysqld.exe" goto :DEMO_MODE

set "DATADIR=%WROOT%\mysql-data"
set "TMPDIR=%WROOT%\mysql-tmp"
if not exist "%TMPDIR%" mkdir "%TMPDIR%" >nul 2>&1
set "TMP=%TMPDIR%"
set "TEMP=%TMPDIR%"
set "DSH_DATADIR=%DATADIR%"
set "DSH_TMPDIR=%TMPDIR%"
set "MODE=MySQL"
set "PROFARGS="
set "SPRINGPROFILE="

call :PORT_BUSY %PORT%
if not errorlevel 1 goto :MYSQL_OK
echo [2/4] 正在启动 MySQL（会弹出一个最小化窗口，请勿关闭）...
start "MySQL 8 (%PORT%)" /min "%~dp0start-mysql.cmd"
set /a W=0
:WAIT_MYSQL
call :PORT_BUSY %PORT%
if not errorlevel 1 goto :MYSQL_OK
ping -n 2 127.0.0.1 >nul
set /a W+=1
if %W% lss 45 goto :WAIT_MYSQL
echo [警告] MySQL 90 秒内未就绪，自动切换到内存数据库演示模式。
goto :DEMO_MODE

:MYSQL_OK
echo [2/4] MySQL 已就绪: 127.0.0.1:%PORT%

"%MYSQLCLI%" -u root -p%DB_PASS% --protocol=TCP -h 127.0.0.1 -P %PORT% -e "SELECT 1;" >nul 2>&1
if not errorlevel 1 goto :PASS_OK
"%MYSQLCLI%" -u root --protocol=TCP -h 127.0.0.1 -P %PORT% -e "SELECT 1;" >nul 2>&1
if errorlevel 1 goto :DEMO_MODE
"%MYSQLCLI%" -u root --protocol=TCP -h 127.0.0.1 -P %PORT% -e "ALTER USER 'root'@'localhost' IDENTIFIED BY '%DB_PASS%';" >nul 2>&1
:PASS_OK

"%MYSQLCLI%" -u root -p%DB_PASS% --protocol=TCP -h 127.0.0.1 -P %PORT% -e "USE campus_lost_found; SELECT 1;" >nul 2>&1
if not errorlevel 1 goto :DB_OK
echo [3/4] 首次运行：创建数据库并导入演示数据 ...
"%MYSQLCLI%" -u root -p%DB_PASS% --protocol=TCP -h 127.0.0.1 -P %PORT% --default-character-set=utf8mb4 < "%~dp0sql\schema.sql"
if errorlevel 1 goto :DEMO_MODE
"%MYSQLCLI%" -u root -p%DB_PASS% --protocol=TCP -h 127.0.0.1 -P %PORT% --default-character-set=utf8mb4 < "%~dp0sql\test-data.sql" >nul 2>&1
:DB_OK
echo [3/4] 数据库已就绪（MySQL，数据会保存）
goto :APP

:DEMO_MODE
set "MODE=内存数据库（演示模式）"
if defined TC (
    set "TMPDIR=%TC%\mysql-tmp"
) else (
    set "TMPDIR=%TEMP%"
)
set "PROFARGS=--spring.profiles.active=demo"
set "SPRINGPROFILE=-Dspring-boot.run.profiles=demo"
echo [2/4] 未找到可写目录或 MySQL 不可用，使用内存数据库演示模式
echo [3/4] 演示数据会在启动时自动生成（重启后重置，正式演示请用 MySQL）
goto :APP

:APP
call :HTTP_READY
if not errorlevel 1 (
    echo [4/4] 项目已经在运行，正在打开浏览器...
    start "" http://localhost:8080
    goto :HOLD
)

if not defined JAR if not defined MVN (
    echo [错误] 找不到预编译 JAR，也未找到 Maven，无法启动项目。
    goto :HOLD
)

echo [4/4] 正在启动项目（模式：%MODE%）...
echo       项目在独立窗口“校园失物招领 (8080)”中运行，请不要关闭它。
echo.
if defined JAR (
    start "校园失物招领 (8080)" /min "%JAVA%" -jar "%JAR%" %PROFARGS%
) else (
    if defined SPRINGPROFILE (
        start "校园失物招领 (8080)" /min cmd /c ""%MVN%" %MOFF% %MSET% %SPRINGPROFILE% -f "%~dp0pom.xml" spring-boot:run"
    ) else (
        start "校园失物招领 (8080)" /min cmd /c ""%MVN%" %MOFF% %MSET% -f "%~dp0pom.xml" spring-boot:run"
    )
)

set /a A=0
:WAIT_APP
call :HTTP_READY
if not errorlevel 1 goto :APP_UP
ping -n 2 127.0.0.1 >nul
set /a A+=1
if %A% lss 60 goto :WAIT_APP
echo.
echo [警告] 项目 120 秒内未就绪，请查看“校园失物招领 (8080)”窗口里的日志。
goto :HOLD

:APP_UP
echo ============================================================
echo   启动完成！正在打开浏览器： http://localhost:8080
echo   登录账号： tl / zhangsan / lisi   密码都是 123456
echo ------------------------------------------------------------
echo   当前模式： %MODE%
echo   关闭“校园失物招领 (8080)”窗口 = 停止项目
echo   关闭 MySQL 窗口            = 停止数据库
echo ============================================================
start "" http://localhost:8080
goto :HOLD

rem ---------------- 子程序 ----------------
:STRIP_TC
if "%TC:~-1%"=="\" set "TC=%TC:~0,-1%"
exit /b 0

:TRYROOT
if defined WROOT exit /b 0
if "%~1"=="" exit /b 0
if not exist "%~1" mkdir "%~1" >nul 2>&1
> "%~1\.__wt" echo ok 2>nul
if not exist "%~1\.__wt" exit /b 0
del "%~1\.__wt" >nul 2>&1
for %%I in ("%~1") do set "WROOT=%%~fI"
exit /b 0

:HTTP_READY
where curl.exe >nul 2>&1
if errorlevel 1 (
    call :PORT_BUSY 8080
    exit /b %errorlevel%
)
curl.exe -s -o nul -m 2 http://127.0.0.1:8080/ >nul 2>&1
if not errorlevel 1 exit /b 0
exit /b 1

:PORT_BUSY
netstat -ano | findstr /r /c:":%~1 .*LISTENING" >nul
if errorlevel 1 exit /b 1
exit /b 0

:HOLD
echo.
echo 窗口保持打开，可直接关闭。
pause
endlocal
exit /b 0
