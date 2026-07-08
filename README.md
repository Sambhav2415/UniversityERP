# 🎓 University ERP System

A desktop-based University Enterprise Resource Planning (ERP) System developed using Java, Swing, JDBC, MySQL, and Maven.

## Features

- Secure Authentication
- Role Based Access Control
- Student Management
- Instructor Management
- Department Management
- Course Management
- Section Management
- Attendance Tracking
- Grade Management
- Enrollment Management
- Administrative Logs

## Tech Stack

- Java
- Swing
- JDBC
- MySQL
- Maven

## Database

The project uses two databases.

### auth_db

- Roles
- User Authentication
- Password Management

### erp_db

- Departments
- Students
- Instructors
- Courses
- Sections
- Attendance
- Grades
- Enrollments

## Setup

1. Clone the repository

2. Create

```
auth_db
```

and

```
erp_db
```

3. Execute all SQL scripts from

```
SQL_QUERIES/
```

4. Configure

```
config.properties
```

5. Run

```
mvn clean install
```

## Author

Sambhav Jain

B.Tech Electronics and Communication Engineering