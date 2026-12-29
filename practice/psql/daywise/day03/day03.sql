\set ON_ERROR_STOP on

\echo '=== DAY 03: DATA TYPES AND CREATE TABLE ==='

\echo '1. Verify current database'

SELECT current_database();

\echo '2. Create campus schema'

CREATE SCHEMA IF NOT EXISTS campus;

\echo '3. Create students table'

CREATE TABLE IF NOT EXISTS campus.students (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

\echo '4. Create courses table'

CREATE TABLE IF NOT EXISTS campus.courses (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(20),
    title VARCHAR(200),
    credits INTEGER,
    capacity INTEGER
);

\echo '5. List campus tables'

\dt campus.*

\echo '6. Inspect students table'

\d campus.students

\echo '7. Inspect courses table'

\d campus.courses

\echo '8. Verify table columns'

SELECT
    table_name,
    column_name,
    data_type,
    is_nullable,
    column_default
FROM information_schema.columns
WHERE table_schema = 'campus'
ORDER BY table_name, ordinal_position;

\echo '=== DAY 03 COMPLETE ==='