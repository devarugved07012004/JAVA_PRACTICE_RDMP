\set ON_ERROR_STOP on
\echo '=== DAY 07: REBUILD AND REVIEW ==='
\echo 'WARNING: rebuild deletes rows in campus.students and campus.courses'
DROP TABLE IF EXISTS campus.courses;
DROP TABLE IF EXISTS campus.students;
CREATE TABLE campus.students (
 id BIGSERIAL PRIMARY KEY,
 first_name VARCHAR(100) NOT NULL,
 last_name VARCHAR(100) NOT NULL,
 email VARCHAR(255) NOT NULL CONSTRAINT uq_students_email UNIQUE,
 created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE TABLE campus.courses (
 id BIGSERIAL PRIMARY KEY,
 code VARCHAR(20) NOT NULL CONSTRAINT uq_courses_code UNIQUE,
 title VARCHAR(200),
 credits INTEGER CONSTRAINT chk_courses_credits CHECK (credits > 0),
 capacity INTEGER CONSTRAINT chk_courses_capacity CHECK (capacity > 0)
);
INSERT INTO campus.students(first_name,last_name,email) VALUES
 ('Rugved','Deva','rugved.new@example.com'),
 ('Rahul','Sharma','rahul@example.com'),
 ('Priya','Rao','priya@example.com'),
 ('Amit','Kumar','amit@example.com'),
 ('Asha','Patel','asha@example.com');
INSERT INTO campus.courses(code,title,credits,capacity) VALUES
 ('CS101','Java Fundamentals',4,30),
 ('DB201','SQL and PostgreSQL',3,25),
 ('MATH201','Discrete Mathematics',5,40),
 ('WEB101','Web Development',3,35);
\echo 'Final counts'
SELECT COUNT(*) AS students FROM campus.students;
SELECT COUNT(*) AS courses FROM campus.courses;
\echo 'Review query'
SELECT code,title,credits FROM campus.courses WHERE credits >= 3 ORDER BY credits DESC,title LIMIT 3;
\d campus.students
\d campus.courses
\echo '=== DAY 07 COMPLETE ==='
