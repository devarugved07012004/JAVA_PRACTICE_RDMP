\set ON_ERROR_STOP on
\echo '=== DAY 04: CONSTRAINTS ==='
\echo 'Inspect starting schema'
\d campus.students
\d campus.courses
ALTER TABLE campus.students ADD CONSTRAINT uq_students_email UNIQUE (email);
ALTER TABLE campus.courses ALTER COLUMN code SET NOT NULL;
ALTER TABLE campus.courses ADD CONSTRAINT uq_courses_code UNIQUE (code);
ALTER TABLE campus.courses ADD CONSTRAINT chk_courses_credits CHECK (credits > 0);
ALTER TABLE campus.courses ADD CONSTRAINT chk_courses_capacity CHECK (capacity > 0);
\echo 'Demonstrate NOT NULL rejection without changing data'
DO $$ BEGIN
 BEGIN
  INSERT INTO campus.students(first_name,last_name,email) VALUES(NULL,'Demo','bad-null@example.com');
 EXCEPTION WHEN not_null_violation THEN RAISE NOTICE 'EXPECTED: NOT NULL rejected';
 END;
END $$;
\echo 'Demonstrate CHECK rejection'
DO $$ BEGIN
 BEGIN
  INSERT INTO campus.courses(code,title,credits,capacity) VALUES('BAD0','Invalid credits',0,10);
 EXCEPTION WHEN check_violation THEN RAISE NOTICE 'EXPECTED: CHECK rejected credits=0';
 END;
END $$;
\echo 'Demonstrate UNIQUE rejection within a rolled-back block'
DO $$ BEGIN
 BEGIN
  INSERT INTO campus.students(first_name,last_name,email) VALUES('Demo','One','duplicate-demo@example.com');
  INSERT INTO campus.students(first_name,last_name,email) VALUES('Demo','Two','duplicate-demo@example.com');
 EXCEPTION WHEN unique_violation THEN RAISE NOTICE 'EXPECTED: UNIQUE rejected duplicate email; demo inserts rolled back';
 END;
END $$;
\d campus.students
\d campus.courses
\echo '=== DAY 04 COMPLETE ==='
