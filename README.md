# Course Registration System (`student-management-using-java`)

A local Java desktop application built with **Java Swing** and **SQLite** (via JDBC). Everything runs locally with no external database server or network connection required.

---

## Features

| Feature | Description |
|---|---|
| Student Registration | Add, update, and delete students (`student_id`, `student_name`, `department`, `semester`) |
| Course Management | View 10 pre-loaded courses, register or drop courses |
| Registered Courses | View registrations per student and total credits (maximum 25 credits) |
| Search | Search students or courses by ID (case-insensitive partial match) |
| Input Validation | Regex and `DocumentFilter` input validation with status dialogs |
| Persistent Storage | Embedded SQLite database (`course_registration.db`) created automatically on startup |

---

## Prerequisites

- **Java JDK 17** or later (uses `var` in `DBConnection.java`)
- No external database installation needed (the SQLite JDBC driver JAR is included in `lib/`)

---

## Setup and Run

### 1. Compile

**Windows (PowerShell or Command Prompt):**
```bash
javac -cp ".;lib/*" Main.java com/project/database/*.java com/project/model/*.java com/project/dao/*.java com/project/view/*.java
```

**macOS / Linux:**
```bash
javac -cp ".:lib/*" Main.java com/project/database/*.java com/project/model/*.java com/project/dao/*.java com/project/view/*.java
```

### 2. Run

**Windows:**
```bash
java -cp ".;lib/*" Main
```

**macOS / Linux:**
```bash
java -cp ".:lib/*" Main
```

On startup, the application automatically:
1. Creates `course_registration.db` in the working directory if it does not already exist.
2. Initializes the `students`, `courses`, and `registrations` tables with `PRAGMA foreign_keys = ON`.
3. Seeds 10 sample courses when the `courses` table is empty.
4. Launches the Swing GUI (`CourseRegistrationFrame`).

---

## Project Structure

```text
student-management-using-java/
├── .gitignore
├── Main.java                                # Application entry point
├── README.md
├── com/
│   └── project/
│       ├── dao/
│       │   ├── CourseDAO.java               # Course DAO interface
│       │   ├── CourseDAOImpl.java           # Course JDBC implementation
│       │   ├── RegistrationDAO.java         # Registration DAO interface
│       │   ├── RegistrationDAOImpl.java     # Register/drop/credit-cap logic
│       │   ├── StudentDAO.java              # Student DAO interface
│       │   └── StudentDAOImpl.java          # Student CRUD JDBC implementation
│       ├── database/
│       │   └── DBConnection.java            # SQLite connection singleton and schema seed
│       ├── model/
│       │   ├── Course.java                  # Course entity
│       │   ├── Registration.java            # Registration entity
│       │   └── Student.java                 # Student entity
│       └── view/
│           └── CourseRegistrationFrame.java # Clean light-theme Swing GUI (4 tabs)
└── lib/
    └── sqlite-jdbc-3.46.1.3.jar             # Bundled SQLite JDBC driver
```

---

## Database Schema

### `students`

| Column | Type | Constraint |
|---|---|---|
| `student_id` | `TEXT` | `PRIMARY KEY` |
| `student_name` | `TEXT` | `NOT NULL` |
| `department` | `TEXT` | `NOT NULL` |
| `semester` | `TEXT` | `NOT NULL` |

### `courses`

| Column | Type | Constraint |
|---|---|---|
| `course_id` | `TEXT` | `PRIMARY KEY` |
| `course_name` | `TEXT` | `NOT NULL` |
| `credits` | `INTEGER` | `NOT NULL` |
| `faculty` | `TEXT` | `NOT NULL` |

### `registrations`

| Column | Type | Constraint |
|---|---|---|
| `id` | `INTEGER` | `PRIMARY KEY AUTOINCREMENT` |
| `student_id` | `TEXT` | `NOT NULL`, `FOREIGN KEY` -> `students(student_id)` `ON DELETE CASCADE` |
| `course_id` | `TEXT` | `NOT NULL`, `FOREIGN KEY` -> `courses(course_id)` `ON DELETE CASCADE` |
| — | — | `UNIQUE (student_id, course_id)` |

---

## Pre-Loaded Sample Courses

| Course ID | Course Name | Credits | Faculty |
|---|---|---|---|
| `CS101` | Java Programming | 4 | Dr. Sharma |
| `CS102` | Object-Oriented Programming | 4 | Prof. Gupta |
| `CS103` | Database Management Systems | 3 | Dr. Patel |
| `CS104` | Operating Systems | 4 | Prof. Mehta |
| `CS105` | Data Structures | 3 | Dr. Reddy |
| `CS106` | Computer Networks | 3 | Prof. Iyer |
| `CS107` | Software Engineering | 3 | Dr. Singh |
| `CS108` | Web Technologies | 4 | Prof. Kumar |
| `MA101` | Engineering Mathematics | 4 | Dr. Joshi |
| `EC101` | Digital Electronics | 3 | Prof. Nair |

---

## Design Principles and Technologies

- **OOP and DAO Pattern:** Model classes (`Student`, `Course`, `Registration`) with encapsulated fields; DAO interfaces (`StudentDAO`, `CourseDAO`, `RegistrationDAO`) separated from JDBC implementations and the Swing UI.
- **Singleton Connection:** `DBConnection.getInstance()` manages the SQLite connection and schema initialization.
- **Parameterized SQL:** All queries use `PreparedStatement`.
- **Technologies:** Java 17+, Java Swing (`javax.swing`, `java.awt`), JDBC (`java.sql`), SQLite (`sqlite-jdbc-3.46.1.3.jar`).
