\set ON_ERROR_STOP on
\echo '=== DAY 10: OUTER JOIN ==='
SELECT s.id,s.first_name,e.course_id FROM campus.students s LEFT JOIN campus.enrollments e ON e.student_id=s.id ORDER BY s.id,e.course_id;
SELECT s.id,s.first_name FROM campus.students s LEFT JOIN campus.enrollments e ON e.student_id=s.id WHERE e.id IS NULL;
SELECT c.id,c.title FROM campus.courses c LEFT JOIN campus.enrollments e ON e.course_id=c.id WHERE e.id IS NULL;
\echo 'RIGHT JOIN preserving all students'
SELECT s.id,s.first_name,e.course_id FROM campus.enrollments e RIGHT JOIN campus.students s ON s.id=e.student_id ORDER BY s.id,e.course_id;
\echo 'FULL JOIN preserving both sides'
SELECT s.id AS student_id,e.id AS enrollment_id FROM campus.students s FULL JOIN campus.enrollments e ON e.student_id=s.id ORDER BY s.id,e.id;
\echo '=== DAY 10 COMPLETE ===' 
