\set ON_ERROR_STOP on
\echo '=== DAY 01: POSTGRESQL PRACTICAL ==='
\echo '1. Server version'
SELECT version();
\echo '2. Current database and role'
SELECT current_database() AS database_name, current_user AS database_user;
\echo '3. Connection information'
\conninfo
\echo '4. List databases'\set ON_ERROR_STOP on

\echo '=== DAY 01: POSTGRESQL PRACTICAL ==='

\echo '1. Server version'
SELECT version();

\echo '2. Current database and role'
SELECT current_database() AS database_name,
       current_user AS database_user;

\echo '3. Connection information'
\conninfo

\echo '4. List databases'
\l

\echo '5. Tables in learn_sql (may be empty)'
SELECT schemaname, tablename
FROM pg_catalog.pg_tables
WHERE schemaname = 'public'
ORDER BY tablename;

\echo '6. Create a temporary practice database if needed'
SELECT 'CREATE DATABASE day1_practice'
WHERE NOT EXISTS (
    SELECT 1
    FROM pg_database
    WHERE datname = 'day1_practice'
) \gexec

\echo '7. Verify temporary database'
SELECT datname
FROM pg_database
WHERE datname = 'day1_practice';

\echo '8. Connect to the temporary database'
\connect day1_practice

SELECT current_database() AS connected_database;

\echo '9. Return to learn_sql'
\connect learn_sql

SELECT current_database() AS connected_database;

\echo '10. Remove only the temporary database'
DROP DATABASE day1_practice;

\echo '11. Confirm it was removed'
SELECT COUNT(*) AS remaining_day1_practice_databases
FROM pg_database
WHERE datname = 'day1_practice';

\echo '=== DAY 01 COMPLETE ==='
\l
\echo '5. Tables in learn_sql (may be empty)'
\dt
\echo '6. Create a temporary practice database if needed'
SELECT 'CREATE DATABASE day1_practice' WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'day1_practice') \gexec
\echo '7. Verify temporary database'
SELECT datname FROM pg_database WHERE datname = 'day1_practice';
\echo '8. Connect to the temporary database'
\connect day1_practice
SELECT current_database() AS connected_database;
\echo '9. Return to learn_sql'
\connect learn_sql
SELECT current_database() AS connected_database;
\echo '10. Remove only the temporary database'
DROP DATABASE day1_practice;
\echo '11. Confirm it was removed'
SELECT COUNT(*) AS remaining_day1_practice_databases FROM pg_database WHERE datname = 'day1_practice';
\echo '=== DAY 01 COMPLETE ==='
