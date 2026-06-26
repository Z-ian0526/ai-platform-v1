@echo off
REM ==========================================
REM 启动 PostgreSQL 服务
REM 如果已注册为 Windows 服务则不用此脚本
REM ==========================================
set PG_BIN=D:\PostgreSQL\pgsql\bin
set PG_DATA=D:\PostgreSQL\data
set PATH=%PG_BIN%;%PATH%

echo Starting PostgreSQL...
pg_ctl -D "%PG_DATA%" start
if %ERRORLEVEL% equ 0 (
    echo PostgreSQL started on port 5432
) else (
    echo Try: 'pg_ctl -D "%PG_DATA%" status'
)
