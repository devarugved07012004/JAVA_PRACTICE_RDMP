\set ON_ERROR_STOP on
\echo '=== DAY 09: INNER JOIN ==='
SELECT s.first_name,s.last_name,c.title,e.enrolled_on,e.grade FROM campus.enrollments e INNER JOIN campus.students s ON s.id=e.student_id INNER JOIN campus.courses c ON c.id=e.course_id ORDER BY s.id,c.id;
SELECT c.title,COUNT(e.id) AS enrolled FROM campus.courses c INNER JOIN campus.enrollments e ON e.course_id=c.id GROUP BY c.id,c.title ORDER BY c.id;
\echo '=== DAY 09 COMPLETE ===' 
