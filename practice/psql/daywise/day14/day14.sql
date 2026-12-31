\set ON_ERROR_STOP on
\echo '=== DAY 14: NORMALIZATION ==='
CREATE SCHEMA IF NOT EXISTS normalization_practice;
DROP TABLE IF EXISTS normalization_practice.enrollments;
DROP TABLE IF EXISTS normalization_practice.courses;
DROP TABLE IF EXISTS normalization_practice.instructors;
DROP TABLE IF EXISTS normalization_practice.students;
CREATE TABLE normalization_practice.students(id BIGINT PRIMARY KEY,name TEXT NOT NULL,email TEXT NOT NULL UNIQUE);
CREATE TABLE normalization_practice.instructors(id BIGINT PRIMARY KEY,name TEXT NOT NULL,email TEXT NOT NULL UNIQUE);
CREATE TABLE normalization_practice.courses(id BIGINT PRIMARY KEY,title TEXT NOT NULL,instructor_id BIGINT NOT NULL REFERENCES normalization_practice.instructors(id));
CREATE TABLE normalization_practice.enrollments(student_id BIGINT NOT NULL REFERENCES normalization_practice.students(id),course_id BIGINT NOT NULL REFERENCES normalization_practice.courses(id),grade NUMERIC(5,2),PRIMARY KEY(student_id,course_id));
INSERT INTO normalization_practice.students VALUES(1,'Rugved','rugved@example.com'),(2,'Priya','priya@example.com');
INSERT INTO normalization_practice.instructors VALUES(1,'Rahul','rahul.teacher@example.com'),(2,'Amit','amit.teacher@example.com');
INSERT INTO normalization_practice.courses VALUES(101,'Java',1),(102,'SQL',2);
INSERT INTO normalization_practice.enrollments VALUES(1,101,90),(1,102,85),(2,101,95);
SELECT s.name AS student_name,s.email AS student_email,c.title AS course_title,i.name AS instructor_name,i.email AS instructor_email,e.grade FROM normalization_practice.enrollments e JOIN normalization_practice.students s ON s.id=e.student_id JOIN normalization_practice.courses c ON c.id=e.course_id JOIN normalization_practice.instructors i ON i.id=c.instructor_id ORDER BY s.id,c.id;
\echo '=== DAY 14 COMPLETE ===' 
