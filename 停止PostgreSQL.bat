@echo off
REM ==========================================
REM Í£Ö¹ PostgreSQL ·þÎñ
REM ==========================================
set PG_BIN=D:\PostgreSQL\pgsql\bin
set PG_DATA=D:\PostgreSQL\data
set PATH=%PG_BIN%;%PATH%

echo Stopping PostgreSQL...
pg_ctl -D "%PG_DATA%" stop
echo Done.
