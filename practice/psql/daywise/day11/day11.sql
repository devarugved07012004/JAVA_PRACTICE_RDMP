\set ON_ERROR_STOP on
\echo '=== DAY 11: AGGREGATES ==='
SELECT COUNT(*) AS all_rows,COUNT(grade) AS graded_rows,AVG(grade) AS average_grade,MIN(grade) AS minimum_grade,MAX(grade) AS maximum_grade,SUM(grade) AS total_grades FROM campus.enrollments;
SELECT c.title,COUNT(e.id) AS enrollments,AVG(e.grade) AS avg_grade FROM campus.courses c LEFT JOIN campus.enrollments e ON e.course_id=c.id GROUP BY c.id,c.title ORDER BY c.id;
SELECT course_id,COUNT(*) AS enrollments FROM campus.enrollments GROUP BY course_id HAVING COUNT(*) >= 2 ORDER BY course_id;
\echo '=== DAY 11 COMPLETE ===' 
