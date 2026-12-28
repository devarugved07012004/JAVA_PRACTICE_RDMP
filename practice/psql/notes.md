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
| 03 | Data Types & CREATE TABLE | Pending | Pending |
| 04 | Constraints | Pending | Pending |
| 05 | CRUD Operations | Pending | Pending |
| 06 | Filtering & Sorting | Pending | Pending |
| 07 | Week 1 Revision | Pending | Pending |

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

# Day 03 — Data Types & CREATE TABLE

Status: Not Started

## Concepts Learned

(To be updated after the lesson)

## Important Observations

(To be updated after practical execution)

## Errors Encountered

(To be updated if necessary)

## Assessment

- Theory: Pending
- Practical: Pending

---

# Important Lessons

1. Database and DBMS are different concepts.
2. SQL is a language; PostgreSQL is database software.
3. psql is a client, not the database server.
4. Primary keys identify records.
5. Foreign keys establish and validate relationships.
6. Many-to-many relationships commonly use junction tables.
7. Database constraints protect data integrity.
8. SQL scripts can be executed and their outputs saved.
