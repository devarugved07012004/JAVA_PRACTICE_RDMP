\set ON_ERROR_STOP on

\echo '=== DAY 03 ASSESSMENT: employees_practice ==='

CREATE SCHEMA IF NOT EXISTS campus;

CREATE TABLE IF NOT EXISTS campus.employees_practice (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    salary NUMERIC(10, 2),
    is_active BOOLEAN DEFAULT TRUE,
    joining_date DATE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

\echo '=== TABLE CREATED ==='
