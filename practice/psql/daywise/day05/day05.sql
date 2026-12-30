\set ON_ERROR_STOP on
\echo '=== DAY 05: CRUD ==='
\echo 'Reset sample rows only (do not affect table definitions)'
TRUNCATE TABLE campus.students, campus.courses RESTART IDENTITY;
INSERT INTO campus.students(first_name,last_name,email) VALUES
 ('Rugved','Deva','rugved@example.com'),
 ('Rahul','Sharma','rahul@example.com'),
 ('Priya','Rao','priya@example.com'),
 ('Amit','Kumar','amit@example.com'),
 ('Asha','Patel','asha@example.com');
INSERT INTO campus.courses(code,title,credits,capacity) VALUES
 ('CS101','Java Fundamentals',4,30),
 ('DB201','SQL and PostgreSQL',3,25),
 ('MATH201','Discrete Mathematics',5,40),
 ('WEB101','Web Development',3,35);
\echo 'READ: selected columns'
SELECT id,first_name,last_name,email FROM campus.students ORDER BY id;
\echo 'UPDATE: safe WHERE'
UPDATE campus.students SET email='rugved.new@example.com' WHERE id=1;
SELECT id,email FROM campus.students WHERE id=1;
\echo 'DELETE: safe WHERE'
DELETE FROM campus.students WHERE id=5;
SELECT COUNT(*) AS student_count FROM campus.students;
SELECT COUNT(*) AS course_count FROM campus.courses;
\echo '=== DAY 05 COMPLETE ==='
