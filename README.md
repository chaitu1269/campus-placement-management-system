# Campus Placement Management System (JDBC)

A menu-driven Java console application built with **Java 21**, **JDBC**, and **MySQL 8.x** for managing campus student registrations, job postings, eligibility checks, job applications, and placement reports.

## Features
- **Student Registration**: Registers student details, six semester marks (`0–100`), calculated average, and unique uppercase skills in a single JDBC transaction with batch inserts.
- **Admin Menu**: View all students, add jobs, view all jobs, view all applications, update `PENDING` application statuses (`SELECTED` / `REJECTED`), and view summary reports.
- **Student Menu**: View profile, check job eligibility (`average >= min_percentage`), apply for eligible jobs (with duplicate prevention), and track application status.

## Tech Stack
- **Java**: JDK 21
- **Database**: MySQL 8.x (`campus_placement_db`)
- **Connectivity**: JDBC (`mysql-connector-j`)

## Setup & Run
1. Run `schema.sql` in MySQL to create `campus_placement_db` and the 5 normalized tables.
2. Update `url`, `username`, and `password` in `src/com/codegnan/app/cpms/Main.java` if needed.
3. Add the MySQL Connector/J JAR to your project's classpath / Eclipse Build Path.
4. Compile and run `com.codegnan.app.cpms.Main`.
