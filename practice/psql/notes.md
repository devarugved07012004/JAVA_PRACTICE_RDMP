# SQL & PostgreSQL Learning Journal

## Module Information

- Module: 07 — SQL & PostgreSQL
- Duration: 28 Days
- PostgreSQL Version: 15.6
- Practice Database: learn_sql
- Database User: postgres
- Host: localhost
- Port: 5432

> Security: Never store database passwords in this file.

---

# Learning Progress

| Day | Topic | Theory | Practical |
|-----|-------|--------|-----------|
| 01 | PostgreSQL Setup & Introduction | Completed | Completed |
| 02 | Relational Database Concepts | Completed | Completed |
| 03 | Data Types & CREATE TABLE | Completed | Completed |
| 04 | Constraints | Completed | Completed |
| 05 | CRUD Operations | Completed | Completed |
| 06 | Filtering & Sorting | Completed | Completed |
| 07 | Week 1 Revision | Completed | Completed |
| 08 | Junction Tables | Pending | Pending |
| 09 | INNER JOIN | Pending | Pending |
| 10 | OUTER JOINs | Pending | Pending |
| 11 | Aggregates & HAVING | Pending | Pending |
| 12 | Subqueries | Pending | Pending |
| 13 | Set Operations | Pending | Pending |
| 14 | Normalization | Pending | Pending |
| 15–28 | Advanced PostgreSQL Topics | Pending | Pending |
---

# Day 01 — PostgreSQL Introduction

## Concepts Learned

### Database
An organized collection of data.

### DBMS
Software used to create, manage, retrieve, and modify
data stored in databases.

### RDBMS
A database management system based on the relational model.

### SQL
Structured Query Language used to communicate with
relational databases.

### PostgreSQL
An open-source relational database management system.

### psql
A command-line client used to communicate with PostgreSQL.

## Important Commands

| Command | Purpose |
|---------|---------|
| psql --version | Check psql client version |
| SELECT version(); | Check PostgreSQL server version |
| CREATE DATABASE learn_sql; | Create database |
| \c learn_sql | Connect to database |
| \l | List databases |
| \dt | List tables |
| \q | Exit psql |

## Practical Observations

1. PostgreSQL 15.6 is installed.
2. Configured PostgreSQL PATH without administrator access.
3. Successfully connected to PostgreSQL.
4. Created the learn_sql database.
5. Created and deleted the day1_practice database.
6. Verified database creation and deletion.

## Errors Encountered

### Error 1: psql not recognized

Cause:
PostgreSQL bin directory was missing from Windows PATH.

Solution:
Added PostgreSQL bin directory to User PATH.

### Error 2: Password authentication failed

Cause:
The supplied PostgreSQL credentials were rejected.

Solution:
Connected successfully using valid credentials.

### Error 3: Did not find any relations

Cause:
No matching tables existed in the database.

Observation:
This was expected because we hadn't created tables yet.

## Assessment

- Theory: 94%
- Practical: Completed

## Doubts

- None currently.

---

# Day 02 — Relational Database Concepts

## Concepts Learned

### Table
Stores related records in rows and columns.

### Row
Represents one record.

### Column
Represents an attribute of a record.

### Primary Key
Uniquely identifies each row.
Cannot contain duplicate or NULL values.

### Foreign Key
References an appropriate key in another table
or the same table.

### Referential Integrity
Ensures references between related tables remain valid.

## Relationship Types

### One-to-One (1:1)
One record is associated with at most one record
in another table.

Example:
Student and Student ID Card.

### One-to-Many (1:N)
One record can be associated with multiple records.

Example:
Department and Employees.

### Many-to-Many (M:N)
Multiple records from one table can relate
to multiple records from another table.

Example:
Students and Courses.

### Junction Table
A table used to represent a many-to-many relationship.

Example:
enrollments(student_id, course_id)

## Practical Implementation

Created the following tables:

1. customers
2. products
3. orders
4. order_items
5. addresses

Schema:
day02_practice

## Important Observations

1. Primary keys prevent duplicate identifiers.
2. Foreign keys prevent invalid references.
3. Foreign keys can contain duplicate values.
4. A junction table resolves many-to-many relationships.
5. NOT NULL prevents missing values.
6. UNIQUE prevents duplicate values or combinations.
7. CHECK validates values against a condition.

## Constraint Testing

### Foreign Key Violation

Attempted to create an order for customer 999.

Result:
PostgreSQL rejected the invalid reference.

### Primary Key Violation

Attempted to insert another product with product_id = 1.

Result:
PostgreSQL rejected the duplicate identifier.

## Records Inserted

| Table | Records |
|-------|---------|
| customers | 2 |
| products | 3 |
| orders | 2 |
| order_items | 4 |
| addresses | 3 |

Total Records: 14

## Assessment

- Theory: 97.5%
- Practical: Completed

## Doubts

- None currently.

---
---

# Day 03 — PostgreSQL Data Types & CREATE TABLE

## Status
Completed

## Concepts Learned

### Integer Types
- SMALLINT: 2 bytes
- INTEGER: 4 bytes
- BIGINT: 8 bytes

### SERIAL and BIGSERIAL
- Automatically generate numeric IDs using sequences.
- BIGSERIAL uses BIGINT.
- Sequences may contain gaps.
- BIGSERIAL alone does not guarantee uniqueness.
- PRIMARY KEY enforces uniqueness and NOT NULL.

### String Types
- VARCHAR(n): Variable-length text with a character limit.
- CHAR(n): Fixed-length, space-padded text.
- TEXT: Variable-length text without a declared length limit.

### BOOLEAN
Can store TRUE, FALSE, or NULL.

NULL is not equivalent to FALSE.

### Date and Time
- DATE: Calendar date.
- TIME: Time without date.
- TIMESTAMP: Date and time without time zone.
- TIMESTAMPTZ: Represents an instant in time.

### NUMERIC
Stores exact decimal values.

NUMERIC(10,2):
- Precision: 10 digits.
- Scale: 2 digits.
- Maximum 8 digits before the decimal point.

### UUID
128-bit identifier used when independently generated
identifiers are useful.

## Important SQL Commands

- CREATE SCHEMA
- CREATE TABLE
- CREATE TABLE IF NOT EXISTS
- \dt
- \d

## Practical Implementation

Database: learn_sql
Schema: campus

Created:
1. campus.students
2. campus.courses
3. campus.employees_practice

## Important Observations

1. CREATE TABLE creates structure, not records.
2. BIGSERIAL creates a sequence-backed default.
3. PRIMARY KEY automatically creates a unique index.
4. DEFAULT NOW() provides a timestamp when omitted.
5. DEFAULT does not prevent explicit NULL values.
6. NOT NULL does not prevent empty strings.
7. CREATE TABLE IF NOT EXISTS does not validate an
   existing table's structure.

## Assessment

- Theory: 90%
- Practical: Passed

## Mistakes and Corrections

1. BIGSERIAL does not inspect the previous row.
   It uses a separate sequence.

2. TIMESTAMPTZ does not preserve the original
   time-zone name.

3. NUMERIC is an exact decimal type,
   not an approximate floating-point type.

## Status
Day 03 Completed

---

# Day 04 — PostgreSQL Constraints

## Status
Completed

## Concepts Learned

### NOT NULL
Prevents SQL NULL values.

Does not prevent empty strings.

### UNIQUE
Prevents duplicate non-null values.

A normal PostgreSQL UNIQUE constraint permits
multiple NULL values by default.

### CHECK
Validates values against a condition.

- TRUE: Accepted
- FALSE: Rejected
- UNKNOWN: Accepted

### DEFAULT
Provides a value when a column is omitted
or DEFAULT is explicitly requested.

### PRIMARY KEY
Uniquely identifies each record.

### FOREIGN KEY
Maintains valid references between tables.

### ALTER TABLE
Modifies an existing table definition.

## Practical Implementation

Modified:
- campus.students
- campus.courses

Added:
- Unique student email
- Unique course code
- NOT NULL course code
- Positive credits CHECK
- Positive capacity CHECK

## Constraint Testing

Successfully demonstrated:

1. NOT NULL violation.
2. CHECK violation.
3. UNIQUE violation.

All invalid operations were rejected.

## Important Observations

1. Database constraints protect against invalid writes.
2. Java validation alone is not sufficient.
3. UNIQUE constraints help prevent concurrency-related
   duplicate insertion problems.
4. CHECK and NOT NULL serve different purposes.
5. ALTER TABLE can fail if existing data violates
   the new constraint.

## Assessment
Combined Days 4–7 assessment completed.

---

# Day 05 — CRUD Operations

## Status
Completed

## Concepts Learned

CRUD:
- Create: INSERT
- Read: SELECT
- Update: UPDATE
- Delete: DELETE

### INSERT
Adds records to a table.

### SELECT
Retrieves records.

### UPDATE
Modifies existing records.

### DELETE
Removes records.

## Important SQL Commands

INSERT INTO table_name (...) VALUES (...);

SELECT columns FROM table_name;

UPDATE table_name
SET column = value
WHERE condition;

DELETE FROM table_name
WHERE condition;

## Practical Implementation

Inserted:
- 5 students
- 4 courses

Updated:
- 1 student email

Deleted:
- 1 student

Final Counts:
- Students: 4
- Courses: 4

## Important Observations

1. INSERT can add multiple rows in one statement.
2. Generated IDs can be omitted during INSERT.
3. SELECT * retrieves all columns.
4. UPDATE without WHERE affects all rows.
5. DELETE without WHERE removes all rows.
6. DELETE does not remove the table structure.
7. WHERE conditions should be verified before
   UPDATE or DELETE.

## Assessment
Combined Days 4–7 assessment completed.

---

# Day 06 — Filtering and Sorting

## Status
Completed

## Concepts Learned

### WHERE
Filters rows using conditions.

### AND
Requires both conditions to be TRUE.

### OR
Requires at least one condition to be TRUE.

### IN
Matches a value against a list.

### BETWEEN
Checks an inclusive range.

### LIKE
Case-sensitive pattern matching in PostgreSQL.

### ILIKE
Case-insensitive pattern matching.

### IS NULL
Checks for missing values.

### ORDER BY
Sorts query results.

### LIMIT
Restricts the maximum number of returned rows.

### OFFSET
Skips a specified number of result rows.

## Important Operators

- =
- <>
- >
- <
- >=
- <=
- AND
- OR
- IN
- BETWEEN
- LIKE
- ILIKE
- IS NULL
- IS NOT NULL

## Practical Observations

1. LIKE 'r%' returned zero students.
2. ILIKE 'r%' returned Rahul and Rugved.
3. BETWEEN includes both boundaries.
4. IS NULL must be used instead of = NULL.
5. ORDER BY supports multiple columns.
6. LIMIT and OFFSET are useful for pagination.
7. Pagination should use deterministic ordering.

## Assessment
Combined Days 4–7 assessment completed.

---

# Day 07 — Schema Rebuilding and Revision

## Status
Completed

## Concepts Learned

### DELETE
Removes matching rows.

### TRUNCATE
Efficiently removes all rows.

### DROP TABLE
Removes the table definition and data.

### DROP TABLE IF EXISTS
Removes a table if it exists without failing
when the table is absent.

## Practical Implementation

Successfully:

1. Dropped campus.students.
2. Dropped campus.courses.
3. Recreated both tables.
4. Recreated primary-key and unique constraints.
5. Recreated CHECK constraints.
6. Inserted sample records.
7. Verified final counts.

## Final Database Counts

| Table | Records |
|-------|---------|
| students | 5 |
| courses | 4 |

## Important Observations

1. SQL scripts make database setup reproducible.
2. Schema files define database structures.
3. Seed files populate sample data.
4. Query files contain reusable SQL operations.
5. PostgreSQL supports transactional DDL.
6. Destructive operations should be handled carefully.
7. Database scripts can be version-controlled using Git.

## Assessment

Combined Days 4–7:

- Practical: 96.25%
- Conceptual: 12/12
- Execution: All four scripts completed successfully.

## Status
Week 1 Completed

---

# Week 1 — Final Summary

## Completed Topics

1. Database fundamentals.
2. PostgreSQL installation and configuration.
3. Relational database concepts.
4. Primary keys and foreign keys.
5. Database relationships.
6. PostgreSQL data types.
7. CREATE TABLE.
8. ALTER TABLE.
9. Constraints.
10. CRUD operations.
11. Filtering and sorting.
12. Schema rebuilding.

## Practical Achievements

- Created learn_sql database.
- Created campus schema.
- Created students and courses tables.
- Created employees_practice table.
- Added database constraints.
- Inserted, updated, selected, and deleted records.
- Practiced filtering and sorting.
- Rebuilt tables using SQL scripts.
- Saved execution outputs into daywise folders.

## Important Lessons

1. Always choose appropriate column data types.
2. Use constraints to enforce database integrity.
3. Use primary keys to identify records.
4. Use foreign keys to establish relationships.
5. Never execute UPDATE or DELETE carelessly.
6. Use IS NULL instead of = NULL.
7. Understand the difference between LIKE and ILIKE.
8. Maintain reusable SQL scripts.
9. Keep database credentials out of Git.
10. Test database operations before using them
    in production environments.

## Next Module Topics

Week 2: Days 8–14

- Junction tables
- INNER JOIN
- OUTER JOINs
- Aggregate functions
- Subqueries
- Set operations
- Database normalization

# Important Lessons

1. Database and DBMS are different concepts.
2. SQL is a language; PostgreSQL is database software.
3. psql is a client, not the database server.
4. Primary keys identify records.
5. Foreign keys establish and validate relationships.
6. Many-to-many relationships commonly use junction tables.
7. Database constraints protect data integrity.
8. SQL scripts can be executed and their outputs saved.
