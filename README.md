# University Management System

A Java Swing desktop application for managing university operations, featuring a modern Black & Gold interface and an SQLite database.

## Features

- Admin Login System
- Dashboard with automatic record counts
- Student Management
- Lecturer Management
- Course Management
- Enrollment Management
- Attendance Management
- Examination Results Management
- Payment Management
- Add, Edit, Delete and Search Records
- Automatic SQLite Database Initialization

## Technologies Used

- **Programming Language:** Java 17
- **GUI Framework:** Java Swing
- **Database:** SQLite
- **Build Tool:** Apache Maven
- **IDE:** Visual Studio Code

## Requirements

- JDK 17 or newer
- Apache Maven
- Visual Studio Code
- Extension Pack for Java (recommended)

## How to Run

1. Clone or download this repository.
2. Open the `University-Management-System` folder in VS Code.
3. Open Terminal → New Terminal.
4. Run the following commands:

```bash
mvn clean compile
mvn exec:java
```

Maven automatically downloads the required SQLite JDBC driver.

The database is automatically created at `data/unigold.db` when the application starts for the first time.

## Demo Login

| Field | Value |
|---|---|
| Username | admin |
| Password | admin123 |

## Database Tables

The application automatically creates the following tables:

- Users
- Students
- Lecturers
- Courses
- Enrollments
- Attendance
- Results
- Payments

## Project Structure

```text
University-Management-System/
│
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── unigold/
│
├── data/
├── pom.xml
├── README.md
└── .gitignore
```

## Important Notes

- Foreign-key fields require valid numeric database IDs.
- Dates should use `YYYY-MM-DD` format.
- The database is stored locally.
- Do not upload real student or payment information to GitHub.

## Future Improvements

- Role-based user access
- Password reset functionality
- Advanced reporting
- Improved data validation
- Database backup and restore

## Disclaimer

This project is developed for educational and portfolio purposes. It is not intended for production use without additional security, testing and privacy improvements.

---

**University Management System**  
*Developed using Java Swing and SQLite.*