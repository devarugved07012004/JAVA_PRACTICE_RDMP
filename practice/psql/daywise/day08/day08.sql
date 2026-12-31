\set ON_ERROR_STOP on
\echo '=== DAY 08: ENROLLMENTS ==='
CREATE TABLE IF NOT EXISTS campus.enrollments (id BIGSERIAL PRIMARY KEY, student_id BIGINT NOT NULL REFERENCES campus.students(id), course_id BIGINT NOT NULL REFERENCES campus.courses(id), enrolled_on DATE NOT NULL DEFAULT CURRENT_DATE, grade NUMERIC(5,2) CHECK (grade BETWEEN 0 AND 100), UNIQUE(student_id,course_id));
TRUNCATE campus.enrollments RESTART IDENTITY;
INSERT INTO campus.enrollments(student_id,course_id,grade) VALUES (1,1,90),(1,2,85),(2,1,78),(2,2,NULL),(3,2,92),(3,3,88),(4,1,NULL),(4,3,76);
\echo 'FK and uniqueness checks (caught deliberately)'
DO $$ BEGIN BEGIN INSERT INTO campus.enrollments(student_id,course_id) VALUES(999,1); EXCEPTION WHEN foreign_key_violation THEN RAISE NOTICE 'EXPECTED foreign key violation'; END; BEGIN INSERT INTO campus.enrollments(student_id,course_id) VALUES(1,1); EXCEPTION WHEN unique_violation THEN RAISE NOTICE 'EXPECTED duplicate enrollment violation'; END; END $$;
SELECT COUNT(*) AS enrollments FROM campus.enrollments;
\d campus.enrollments
\echo '=== DAY 08 COMPLETE ===' 
