# Student Grade Tracker

A robust, enterprise-grade Java console application designed to track, manage, and analyze student profiles and academic grades across multiple courses and subjects. Built using **Object-Oriented Programming (OOP)** principles, clean coding standards, proper validation, and advanced data structure features.

---

## Project Overview

The **Student Grade Tracker** is designed for educational administrators and instructors to record student profiles, manage grades for default and custom subjects, and perform grade analytics. The system calculates averages, highest/lowest scores, percentages, letter grades, and pass/fail statuses. It provides full persistence through human-readable flat files and binary serialization backups.

---

## Features

### 1. Student Management (CRUD)
* **Add Student**: Create a student profile including ID, Name, Age, Gender, Course, Section, Email, and Phone.
* **Update Student**: Modify basic details or subject marks. Includes a non-destructive edit feature where pressing Enter preserves existing values.
* **Delete Student**: Delete student records from the database with confirmation.
* **Display All**: Formats and prints a clean, aligned table of all student profiles.

### 2. Subjects and Grade Persistence
* **Predefined Subjects**: Default subjects include:
  * Java
  * Python
  * Database
  * Operating System
  * Computer Networks
* **Custom Subjects**: Instructors can add any number of custom subjects (e.g., Mathematics, Data Structures) on-the-fly.
* **Grade Calculations**:
  * **Average & Percentage**: Dynamically computed based on all recorded marks.
  * **Min/Max Scores**: Identifies highest and lowest marks for each student.
  * **Grading System**:
    * `90.0 - 100.0` = **A+**
    * `80.0 - 89.9`  = **A**
    * `70.0 - 79.9`  = **B**
    * `60.0 - 69.9`  = **C**
    * `50.0 - 59.9`  = **D**
    * `< 50.0`        = **Fail** (Status: FAIL)
  * **Pass/Fail Status**: PASS if the student's average mark is `50.0` or above.

### 3. Analytics and Reporting
* **Class Summary Statistics**: Calculates Class Average, identifies the Class Topper, and names the lowest performing student.
* **Sorting (ArrayList & Comparator)**: Sorts students by:
  * Name (Alphabetical)
  * Average Grade (Descending)
  * Highest Subject Mark (Descending)
  * Student ID (Alphabetical)
* **Searching**: Quick lookup by:
  * Student ID (exact match)
  * Name (partial search, case-insensitive)
  * Course (partial search, case-insensitive)
  * Calculated Letter Grade (e.g., A+, Fail)

### 4. Enterprise Best Practices
* **Encapsulation**: Private fields in model classes accessed through public getters and setters.
* **Interface-Driven Design**: The `GradeManager` class implements a package-private `GradeOperations` interface to promote loose coupling.
* **Validation Layer**: Validates Name (no numbers), Email (RFC-compliant regex), Phone (digits count), and Marks (range 0.0 - 100.0). Checks for duplicate student IDs.
* **Robust File Handling (I/O & Serialization)**:
  * Saves to a pipe-separated plain-text database (`data/students.txt`) which is human-readable and manually editable.
  * Generates a binary serializable backup (`data/students.ser`) utilizing Java's `ObjectOutputStream`.
  * Auto-loads existing databases at startup. Includes fail-safe fallbacks if files are missing or corrupted.
* **Defensive Exception Handling**: Enclosed in global try-catch blocks to prevent JVM crashing due to bad user input or parsing errors.

---

## Project Structure

```
StudentGradeTracker/
│
├── src/
│   ├── Main.java               # Entrypoint. Coordinates startup loading and UI menu loop.
│   ├── Student.java            # Domain entity. Serializable profile and marks map.
│   ├── GradeManager.java       # Interface & implementation of student database CRUD.
│   ├── ReportGenerator.java    # Analytical reporting, sorting comparators, and ASCII tables.
│   ├── FileManager.java        # IO layer. Loads/saves CSV text database and serialized file.
│   ├── InputValidator.java     # Sanitizes and validates user input (Email, Phone, Marks, etc.).
│   └── Menu.java               # Controls CLI menus, interactive input prompts, and display grids.
│
├── data/
│   ├── students.txt            # Pipe-separated plain text database (Loaded on startup).
│   └── students.ser            # Binary Java serialized database backup.
│
└── README.md                   # Project documentation.
```

---

## How to Run

### Prerequisites
* Java Development Kit (JDK) 17 or above.

### Compilation
From the root of the `StudentGradeTracker/` directory, compile the Java source files into the class directory:

```bash
mkdir -p bin
javac -d bin src/*.java
```

### Execution
Run the compiled byte-code:

```bash
java -cp bin Main
```

---

## Sample Output

### 1. Detailed Grade Report (Option 6 -> 1)
```
==========================================================================================================================================
                                                     STUDENT GRADE SUMMARY REPORT                                                         
==========================================================================================================================================
ID         | Name                 | Subject Marks (Subject:Score)                 | Average | Highest | Lowest  | Percent  | Grade  | Status
------------------------------------------------------------------------------------------------------------------------------------------
S1001      | Alice Smith          | Java:92.5, Python:87.0, Database:78.0, Ope... | 87.40   | 92.50   | 78.00   | 87.40 % | A      | PASS  
S1002      | Bob Johnson          | Java:45.0, Python:55.0, Database:50.0, Ope... | 50.00   | 55.00   | 45.00   | 50.00 % | D      | PASS  
S1003      | Charlie Brown        | Java:75.0, Python:80.0, Database:85.0, Ope... | 84.00   | 95.00   | 75.00   | 84.00 % | A      | PASS  
==========================================================================================================================================
CLASS SUMMARY STATISTICS:
Class Average Marks: 73.80
Class Topper       : Alice Smith (ID: S1001) with Average: 87.40 (A)
Lowest Performer   : Bob Johnson (ID: S1002) with Average: 50.00 (D)
==========================================================================================================================================
```

### 2. Search Student Profile by ID (Option 4 -> 1)
```
--- Search Student ---
1. Search by Student ID
2. Search by Name
3. Search by Course
4. Search by Grade
5. Back to Main Menu
Enter Student ID: S1001

========================================
            STUDENT PROFILE             
========================================
Student ID   : S1001
Name         : Alice Smith
Age          : 20
Gender       : Female
Course       : Computer Science
Section      : A
Email        : alice.smith@university.edu
Phone Number : +1234567890
----------------------------------------
Subject Marks:
  Java                : 92.50 / 100
  Python              : 87.00 / 100
  Database            : 78.00 / 100
  Operating System    : 88.00 / 100
  Computer Networks   : 91.50 / 100
----------------------------------------
Average Mark : 87.40%
Grade        : A
Result       : PASS
========================================
```
