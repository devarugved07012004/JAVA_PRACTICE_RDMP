\set ON_ERROR_STOP on
\echo '=== DAY 06: FILTERING AND SORTING ==='
\echo 'WHERE + ILIKE'
SELECT id,first_name,email FROM campus.students WHERE email ILIKE '%@example.com' ORDER BY id;
\echo 'AND / OR (use parentheses)'
SELECT code,title,credits FROM campus.courses WHERE credits >= 4 AND (capacity >= 30 OR code='CS101') ORDER BY code;
\echo 'BETWEEN inclusive'
SELECT code,title,credits FROM campus.courses WHERE credits BETWEEN 3 AND 4 ORDER BY code;
\echo 'IN'
SELECT code,title FROM campus.courses WHERE code IN ('CS101','MATH201') ORDER BY code;
\echo 'LIKE versus ILIKE'
SELECT first_name FROM campus.students WHERE first_name LIKE 'r%';
SELECT first_name FROM campus.students WHERE first_name ILIKE 'r%';
\echo 'IS NULL: optional course title (all current titles are filled)'
SELECT code FROM campus.courses WHERE title IS NULL;
\echo 'ORDER BY, LIMIT, OFFSET'
SELECT code,title,credits FROM campus.courses ORDER BY credits DESC,title ASC LIMIT 3 OFFSET 0;
\echo 'Aggregate COUNT'
SELECT COUNT(*) AS matching_students FROM campus.students WHERE email ILIKE '%@example.com';
\echo '=== DAY 06 COMPLETE ==='
