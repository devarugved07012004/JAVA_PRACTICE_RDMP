\set ON_ERROR_STOP on
\echo '=== DAY 12: SUBQUERIES ==='
SELECT student_id,course_id,grade FROM campus.enrollments WHERE grade > (SELECT AVG(grade) FROM campus.enrollments) ORDER BY student_id,course_id;
SELECT s.id,s.first_name FROM campus.students s WHERE EXISTS (SELECT 1 FROM campus.enrollments e WHERE e.student_id=s.id) ORDER BY s.id;
SELECT c.id,c.title FROM campus.courses c WHERE NOT EXISTS (SELECT 1 FROM campus.enrollments e WHERE e.course_id=c.id) ORDER BY c.id;
SELECT student_id,COUNT(*) AS course_count FROM campus.enrollments GROUP BY student_id HAVING COUNT(*) > (SELECT AVG(n) FROM (SELECT COUNT(*) AS n FROM campus.enrollments GROUP BY student_id) counts) ORDER BY student_id;
\echo '=== DAY 12 COMPLETE ===' 
