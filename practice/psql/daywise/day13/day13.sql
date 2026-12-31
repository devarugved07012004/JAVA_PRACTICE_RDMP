\set ON_ERROR_STOP on
\echo '=== DAY 13: SET OPERATIONS ==='
CREATE TEMP TABLE archived_students(email TEXT);
INSERT INTO archived_students VALUES ('rahul@example.com'),('former@example.com');
\echo 'UNION distinct'
SELECT email FROM campus.students UNION SELECT email FROM archived_students ORDER BY email;
\echo 'UNION ALL keeps duplicates'
SELECT email FROM campus.students UNION ALL SELECT email FROM archived_students ORDER BY email;
\echo 'INTERSECT common emails'
SELECT email FROM campus.students INTERSECT SELECT email FROM archived_students ORDER BY email;
\echo 'EXCEPT active-only emails'
SELECT email FROM campus.students EXCEPT SELECT email FROM archived_students ORDER BY email;
\echo '=== DAY 13 COMPLETE ===' 
