-- PostgreSQL optional extensions for mining platform.
-- PostGIS is reserved for later spatial layer and polygon geometry use.

do $$
begin
    if exists (select 1 from pg_available_extensions where name = 'postgis') then
        create extension if not exists postgis;
    else
        raise notice 'PostGIS extension is not installed on this PostgreSQL instance; skip it for now.';
    end if;
end
$$;
